package com.quiz.chapterquizservice.api.quiz.request;

import com.quiz.chapterquizservice.submission.domain.model.SubmissionAnswerType;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Set;

public record SubmitProblemAnswerRequest(
        @Schema(description = "답안을 제출하는 사용자 ID", example = "1001")
        @NotNull(message = "userId is required")
        @Positive(message = "userId must be positive")
        Long userId,

        @Schema(description = "답안 유형", example = "OBJECTIVE", allowableValues = {"OBJECTIVE", "SUBJECTIVE"})
        @NotNull(message = "answerType is required")
        SubmissionAnswerType answerType,

        @ArraySchema(
                schema = @Schema(description = "객관식 선택 번호", example = "1"),
                arraySchema = @Schema(description = "객관식 제출 시 선택한 번호 목록", example = "[1, 2, 4]", nullable = true)
        )
        Set<Integer> selectedChoiceNumbers,

        @Schema(description = "주관식 제출 답안", example = "Tomcat", nullable = true)
        String subjectiveAnswer
) {

    public boolean hasObjectiveAnswer() {
        return selectedChoiceNumbers != null && !selectedChoiceNumbers.isEmpty();
    }

    public boolean hasSubjectiveAnswer() {
        return subjectiveAnswer != null && !subjectiveAnswer.isBlank();
    }

    public boolean hasValidObjectiveChoiceNumbers() {
        return selectedChoiceNumbers != null
                && !selectedChoiceNumbers.isEmpty()
                && selectedChoiceNumbers.size() <= 5
                && selectedChoiceNumbers.stream().allMatch(choiceNumber -> choiceNumber >= 1 && choiceNumber <= 5);
    }

}
