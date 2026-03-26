package com.quiz.chapterquizservice.api.quiz.request;

import com.quiz.chapterquizservice.submission.domain.model.SubmissionAnswerType;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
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
        @Size(max = 5, message = "selectedChoiceNumbers can contain at most 5 choices")
        Set<@NotNull(message = "selectedChoiceNumbers cannot contain null")
                @Min(value = 1, message = "selectedChoiceNumbers must be between 1 and 5")
                @Max(value = 5, message = "selectedChoiceNumbers must be between 1 and 5") Integer> selectedChoiceNumbers,

        @Schema(description = "주관식 제출 답안", example = "Tomcat", nullable = true, maxLength = 1000)
        @Size(max = 1000, message = "subjectiveAnswer must be at most 1000 characters")
        String subjectiveAnswer
) {

    public boolean hasObjectiveAnswer() {
        return selectedChoiceNumbers != null && !selectedChoiceNumbers.isEmpty();
    }

    public boolean hasSubjectiveAnswer() {
        return subjectiveAnswer != null && !subjectiveAnswer.isBlank();
    }
}
