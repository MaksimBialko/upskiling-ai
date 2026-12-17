package com.upskilling.ai.repository;

import com.upskilling.ai.entity.BehaviorLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BehaviorLogRepository extends JpaRepository<BehaviorLog, Long> {

    List<BehaviorLog> findByStudentIdOrderByDayDescIdDesc(Long studentId);

    List<BehaviorLog> findTop5ByStudentIdOrderByDayDescIdDesc(Long studentId);
}
