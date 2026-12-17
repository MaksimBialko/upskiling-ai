package com.upskilling.ai.service;

import com.upskilling.ai.dto.BehaviorLogDto;
import com.upskilling.ai.dto.CreateBehaviorLogRequest;
import com.upskilling.ai.dto.StudentDto;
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

@Service
public class BehaviorService {

    private static final Logger log = LoggerFactory.getLogger(BehaviorService.class);

    private final StudentRepository studentRepository;
    private final BehaviorLogRepository behaviorLogRepository;
    private final PromptBuilderService promptBuilder;
    private final RecommendationProvider recommendationProvider;

    public BehaviorService(StudentRepository studentRepository,
                           BehaviorLogRepository behaviorLogRepository,
                           PromptBuilderService promptBuilder,
                           RecommendationProvider recommendationProvider) {
        this.studentRepository = studentRepository;
        this.behaviorLogRepository = behaviorLogRepository;
        this.promptBuilder = promptBuilder;
        this.recommendationProvider = recommendationProvider;
    }

    @Transactional(readOnly = true)
    public List<StudentDto> listStudents() {
        return studentRepository.findAll().stream().map(BehaviorService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<BehaviorLogDto> listLogs(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new StudentNotFoundException(studentId);
        }
        return behaviorLogRepository.findByStudentIdOrderByDayDescIdDesc(studentId).stream()
                .map(BehaviorService::toDto)
                .toList();
    }

    // Not transactional on purpose: no DB connection is held during the LLM call.
    public BehaviorLogDto createLog(CreateBehaviorLogRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new StudentNotFoundException(request.studentId()));

        String prompt = promptBuilder.build(student.getId(), request.behaviorRequest(), request.notes());
        String recommendation = recommendationProvider.recommend(prompt);

        BehaviorLog saved = behaviorLogRepository.save(
                new BehaviorLog(student, request.behaviorRequest(), recommendation, request.notes()));
        log.info("Saved behavior log {} for student {}", saved.getId(), student.getId());
        return toDto(saved);
    }

    private static StudentDto toDto(Student s) {
        return new StudentDto(s.getId(), s.getName(), s.getSurname(), s.getAge(), s.getSex());
    }

    private static BehaviorLogDto toDto(BehaviorLog l) {
        return new BehaviorLogDto(l.getId(), l.getBehaviorRequest(), l.getRecommendation(), l.getDay(), l.getNotes());
    }
}
