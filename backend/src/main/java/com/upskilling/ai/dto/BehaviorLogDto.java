package com.upskilling.ai.dto;

import java.time.Instant;

public record BehaviorLogDto(Long id, String behaviorRequest, String recommendation, Instant day, String notes) {
}
