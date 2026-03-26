package com.quiz.chapterquizservice.api.quiz.request;

import com.quiz.chapterquizservice.domain.submission.model.SubmissionAnswerType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.Set;

public record SubmitProblemAnswerRequest(
        @NotNull(message = "userId is required")
        @Positive(message = "userId must be positive")
        Long userId,

        @NotNull(message = "answerType is required")
        SubmissionAnswerType answerType,

        Set<Integer> selectedChoiceNumbers,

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
