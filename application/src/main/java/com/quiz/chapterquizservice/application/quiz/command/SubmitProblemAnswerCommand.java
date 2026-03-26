package com.quiz.chapterquizservice.application.quiz.command;

import com.quiz.chapterquizservice.domain.submission.model.SubmissionAnswerType;
import java.util.Set;

public record SubmitProblemAnswerCommand(
        long problemId,
        long userId,
        SubmissionAnswerType answerType,
        Set<Integer> selectedChoiceNumbers,
        String subjectiveAnswer
) {
}
