package com.upskilling.ai;

import static org.assertj.core.api.Assertions.assertThat;

import com.upskilling.ai.entity.BehaviorLog;
import com.upskilling.ai.entity.Student;
import com.upskilling.ai.repository.BehaviorLogRepository;
import com.upskilling.ai.repository.StudentRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(properties = "dial.api-key=test-key")
@Transactional
class BehaviorLogPersistenceTest {

    @Autowired
    StudentRepository students;

    @Autowired
    BehaviorLogRepository logs;

    @Autowired
    EntityManager entityManager;

    @Test
    void longTextSurvivesRoundTrip() {
        Student student = students.save(new Student("Long", "Text", 9, "male"));
        String longText = "x".repeat(5000);

        Long id = logs.save(new BehaviorLog(student, longText, longText, longText)).getId();
        entityManager.flush();
        entityManager.clear();

        BehaviorLog loaded = logs.findById(id).orElseThrow();
        assertThat(loaded.getBehaviorRequest()).hasSize(5000);
        assertThat(loaded.getRecommendation()).hasSize(5000);
        assertThat(loaded.getNotes()).hasSize(5000);
    }
}
