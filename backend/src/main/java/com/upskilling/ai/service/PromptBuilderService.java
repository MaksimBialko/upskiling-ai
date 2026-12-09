package com.upskilling.ai.service;

import com.upskilling.ai.entity.BehaviorLog;
import com.upskilling.ai.entity.Student;
import com.upskilling.ai.exception.StudentNotFoundException;
import com.upskilling.ai.repository.BehaviorLogRepository;
import com.upskilling.ai.repository.StudentRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// TODO: refine prompt in later iteration
@Service
public class PromptBuilderService {

    private static final Logger log = LoggerFactory.getLogger(PromptBuilderService.class);

    static final int MAX_FIELD_LENGTH = 150;

    // Placeholder system prompt.
    static final String SYSTEM_PROMPT = """
            You are an assistant for primary school teachers. Given a student's profile, their recent \
            behavior history and a new behavior description, reply with one short, practical, \
            age-appropriate recommendation for the teacher. Reply with the recommendation text only.""";

    private final StudentRepository studentRepository;
    private final BehaviorLogRepository behaviorLogRepository;

    public PromptBuilderService(StudentRepository studentRepository, BehaviorLogRepository behaviorLogRepository) {
        this.studentRepository = studentRepository;
        this.behaviorLogRepository = behaviorLogRepository;
    }

    @Transactional(readOnly = true)
    public String build(Long studentId, String behaviorRequest, String notes) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        List<BehaviorLog> history = behaviorLogRepository.findTop5ByStudentIdOrderByDayDescIdDesc(studentId);

        StringBuilder prompt = new StringBuilder(SYSTEM_PROMPT).append("\n\n");
        prompt.append("Student: %s %s, age %d, %s.%n".formatted(
                student.getName(), student.getSurname(), student.getAge(), student.getSex()));

        if (!history.isEmpty()) {
            prompt.append("\nRecent behavior history (newest first):\n");
            for (int i = 0; i < history.size(); i++) {
                BehaviorLog entry = history.get(i);
                prompt.append("%d. Behavior: %s | Recommendation: %s | Notes: %s%n".formatted(
                        i + 1,
                        truncate(entry.getBehaviorRequest()),
                        truncate(entry.getRecommendation()),
                        truncate(entry.getNotes())));
            }
        }

        prompt.append("\nNew behavior: ").append(truncate(behaviorRequest)).append('\n');
        if (notes != null && !notes.isBlank()) {
            prompt.append("Notes: ").append(truncate(notes)).append('\n');
        }

        String result = prompt.toString();
        log.debug("Built prompt:\n{}", result);
        return result;
    }

    static String truncate(String value) {
        if (value == null) {
            return "";
        }
        return value.length() <= MAX_FIELD_LENGTH ? value : value.substring(0, MAX_FIELD_LENGTH);
    }
}
