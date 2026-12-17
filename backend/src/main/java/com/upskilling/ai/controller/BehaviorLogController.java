package com.upskilling.ai.controller;

import com.upskilling.ai.dto.BehaviorLogDto;
import com.upskilling.ai.dto.CreateBehaviorLogRequest;
import com.upskilling.ai.service.BehaviorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/behavior-logs")
public class BehaviorLogController {

    private final BehaviorService behaviorService;

    public BehaviorLogController(BehaviorService behaviorService) {
        this.behaviorService = behaviorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BehaviorLogDto create(@Valid @RequestBody CreateBehaviorLogRequest request) {
        return behaviorService.createLog(request);
    }
}
