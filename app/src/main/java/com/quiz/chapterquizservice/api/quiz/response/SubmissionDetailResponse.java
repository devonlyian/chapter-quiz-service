package com.quiz.chapterquizservice.api.quiz.response;

import com.quiz.chapterquizservice.problem.domain.model.ProblemType;
import com.quiz.chapterquizservice.submission.domain.model.AnswerStatus;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Set;

public record SubmissionDetailResponse(
        @Schema(description = "문제 ID", example = "4")
        long problemId,
        @Schema(description = "단원 ID", example = "2")
        long chapterId,
        @Schema(description = "문제 유형", example = "OBJECTIVE")
        ProblemType problemType,
        @Schema(description = "문제 본문", example = "Spring의 DI 장점을 모두 고르세요.")
        String content,
        @Schema(description = "객관식 선택지 목록")
        List<ProblemChoiceResponse> choices,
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
        Set<String> acceptedSubjectiveAnswers,
        @ArraySchema(
                schema = @Schema(description = "사용자가 선택한 객관식 번호", example = "1"),
                arraySchema = @Schema(description = "사용자가 선택한 객관식 답안", example = "[1, 2, 4]", nullable = true)
        )
        Set<Integer> selectedChoiceNumbers,
        @Schema(description = "사용자가 입력한 주관식 답안", example = "Tomcat", nullable = true)
        String subjectiveAnswer,
        @Schema(description = "문제 정답률. 30명 미만 제출 시 null", example = "null", nullable = true)
        Integer answerCorrectRate
) {
}
