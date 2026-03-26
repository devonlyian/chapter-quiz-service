package com.quiz.chapterquizservice.domain.submission.model;

import java.util.Set;

public record AnswerEvaluation(
        AnswerStatus answerStatus,
        Set<Integer> correctChoiceNumbers,
        Set<String> acceptedSubjectiveAnswers
) {
}
