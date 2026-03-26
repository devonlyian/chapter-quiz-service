package com.quiz.chapterquizservice.api.quiz.response;

import com.quiz.chapterquizservice.problem.domain.model.ProblemType;
import com.quiz.chapterquizservice.submission.domain.model.AnswerStatus;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Set;

public record SubmissionResultResponse(
        @Schema(description = "제출한 문제 ID", example = "4")
        long problemId,
        @Schema(description = "문제 유형", example = "OBJECTIVE")
        ProblemType problemType,
        @Schema(description = "채점 결과", example = "CORRECT", allowableValues = {"CORRECT", "PARTIAL", "WRONG"})
        AnswerStatus answerStatus,
        @Schema(description = "문제 해설", example = "결합도 감소와 테스트 용이성 향상이 핵심입니다.")
        String explanation,
        @ArraySchema(
                schema = @Schema(description = "정답 선지 번호", example = "1"),
                arraySchema = @Schema(description = "객관식 정답 번호 목록", example = "[1, 2, 4]")
        )
        Set<Integer> correctChoiceNumbers,
        @ArraySchema(
                schema = @Schema(description = "허용되는 주관식 정답", example = "tomcat"),
                arraySchema = @Schema(description = "주관식 정답 허용 목록", example = "[]")
        )
        Set<String> acceptedSubjectiveAnswers
) {
}
