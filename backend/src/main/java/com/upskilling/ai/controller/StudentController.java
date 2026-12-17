package com.upskilling.ai.controller;

import com.upskilling.ai.dto.BehaviorLogDto;
import com.upskilling.ai.dto.StudentDto;
import com.upskilling.ai.service.BehaviorService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final BehaviorService behaviorService;

    public StudentController(BehaviorService behaviorService) {
        this.behaviorService = behaviorService;
    }

    @GetMapping
    public List<StudentDto> listStudents() {
        return behaviorService.listStudents();
    }

    @GetMapping("/{id}/logs")
    public List<BehaviorLogDto> listLogs(@PathVariable Long id) {
        return behaviorService.listLogs(id);
    }
}
