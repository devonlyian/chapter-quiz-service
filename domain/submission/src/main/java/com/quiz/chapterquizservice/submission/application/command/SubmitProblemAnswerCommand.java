package com.quiz.chapterquizservice.submission.application.command;

import com.quiz.chapterquizservice.submission.domain.model.SubmissionAnswerType;
import java.util.Set;

public record SubmitProblemAnswerCommand(
        long problemId,
        long userId,
        SubmissionAnswerType answerType,
        Set<Integer> selectedChoiceNumbers,
        String subjectiveAnswer
) {
}
