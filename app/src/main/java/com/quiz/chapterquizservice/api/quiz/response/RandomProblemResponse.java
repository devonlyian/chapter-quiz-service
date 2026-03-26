package com.quiz.chapterquizservice.api.quiz.response;

import com.quiz.chapterquizservice.problem.domain.model.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

public record RandomProblemResponse(
        @Schema(description = "단원 ID", example = "1")
        long chapterId,
        @Schema(description = "문제 ID", example = "2")
        long problemId,
        @Schema(description = "문제 유형", example = "OBJECTIVE")
        ProblemType problemType,
        @Schema(description = "문제 본문", example = "다음 중 자바의 접근 제어자가 아닌 것은 무엇인가요?")
        String content,
        @Schema(description = "객관식 문제의 선택지 목록")
        List<ProblemChoiceResponse> choices,
        @Schema(description = "문제 정답률. 30명 미만 제출 시 null", example = "null", nullable = true)
        Integer answerCorrectRate
) {
}
