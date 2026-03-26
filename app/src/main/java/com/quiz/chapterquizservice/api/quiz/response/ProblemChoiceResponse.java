package com.quiz.chapterquizservice.api.quiz.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProblemChoiceResponse(
        @Schema(description = "선지 번호", example = "4")
        int number,
        @Schema(description = "선지 내용", example = "String")
        String content
) {
}
