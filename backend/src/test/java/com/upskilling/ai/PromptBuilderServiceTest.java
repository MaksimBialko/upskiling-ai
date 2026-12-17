package com.upskilling.ai;

import static org.assertj.core.api.Assertions.assertThat;

import com.upskilling.ai.entity.BehaviorLog;
import com.upskilling.ai.entity.Student;
import com.upskilling.ai.repository.BehaviorLogRepository;
import com.upskilling.ai.repository.StudentRepository;
import com.upskilling.ai.service.PromptBuilderService;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "dial.api-key=test-key")
@Transactional
class PromptBuilderServiceTest {

    @Autowired
    PromptBuilderService promptBuilder;

    @Autowired
    StudentRepository students;

    @Autowired
    BehaviorLogRepository logs;

    private Student newStudent() {
        return students.save(new Student("Test", "Kid", 9, "male"));
    }

    private void addLog(Student student, int daysAgo, String request, String recommendation, String notes) {
        BehaviorLog log = new BehaviorLog(student, request, recommendation, notes);
        log.setDay(Instant.now().minus(daysAgo, ChronoUnit.DAYS));
        logs.save(log);
    }

    @Test
    void truncatesEveryFieldToLimit() {
        Student student = newStudent();
        addLog(student, 1, "A".repeat(200), "B".repeat(200), "C".repeat(200));

        String prompt = promptBuilder.build(student.getId(), "D".repeat(200), "E".repeat(200));

        assertThat(prompt).contains("A".repeat(150)).doesNotContain("A".repeat(151));
        assertThat(prompt).contains("B".repeat(150)).doesNotContain("B".repeat(151));
        assertThat(prompt).contains("C".repeat(150)).doesNotContain("C".repeat(151));
        assertThat(prompt).contains("D".repeat(150)).doesNotContain("D".repeat(151));
        assertThat(prompt).contains("E".repeat(150)).doesNotContain("E".repeat(151));
    }

    @Test
    void includesOnlyLastFiveLogsNewestFirst() {
        Student student = newStudent();
        for (int i = 1; i <= 7; i++) {
            addLog(student, 10 - i, "entry-" + i, "rec", null);
        }

        String prompt = promptBuilder.build(student.getId(), "new", null);

        assertThat(prompt).contains("entry-7", "entry-6", "entry-5", "entry-4", "entry-3");
        assertThat(prompt).doesNotContain("entry-2", "entry-1");
        assertThat(prompt.indexOf("entry-7")).isLessThan(prompt.indexOf("entry-3"));
    }

    @Test
    void doesNotPadWhenFewerThanFiveLogs() {
        Student student = newStudent();
        addLog(student, 2, "first", "rec1", null);
        addLog(student, 1, "second", "rec2", null);

        String prompt = promptBuilder.build(student.getId(), "new", null);

        assertThat(prompt).contains("1. Behavior: second", "2. Behavior: first");
        assertThat(prompt).doesNotContain("3. Behavior");
    }

    @Test
    void omitsHistorySectionWhenNoLogs() {
        Student student = newStudent();

        String prompt = promptBuilder.build(student.getId(), "new", null);

        assertThat(prompt).doesNotContain("Recent behavior history");
        assertThat(prompt).contains("Test Kid, age 9, male").contains("New behavior: new");
    }
}
