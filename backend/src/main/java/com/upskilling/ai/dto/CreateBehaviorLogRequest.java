package com.upskilling.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateBehaviorLogRequest(
        @NotNull(message = "studentId is required") Long studentId,
        @NotBlank(message = "behaviorRequest must not be blank") String behaviorRequest,
        String notes) {
}
