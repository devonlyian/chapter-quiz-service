package com.quiz.chapterquizservice.api.quiz.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RandomProblemRequest(
        @Schema(description = "문제를 조회할 사용자 ID", example = "1001")
        @NotNull(message = "userId is required")
        @Positive(message = "userId must be positive")
        Long userId,
        @Schema(description = "직전에 스킵한 문제 ID", example = "1", nullable = true)
        @Positive(message = "skipProblemId must be positive")
        Long skipProblemId
) {
}
