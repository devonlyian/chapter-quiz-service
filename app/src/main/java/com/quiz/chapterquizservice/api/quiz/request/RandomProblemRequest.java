package com.quiz.chapterquizservice.api.quiz.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RandomProblemRequest(
        @NotNull(message = "userId is required")
        @Positive(message = "userId must be positive")
        Long userId,
        @Positive(message = "skipProblemId must be positive")
        Long skipProblemId
) {
}
