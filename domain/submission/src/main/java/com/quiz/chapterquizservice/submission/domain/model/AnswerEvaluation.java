package com.quiz.chapterquizservice.submission.domain.model;

import java.util.Set;

public record AnswerEvaluation(
        AnswerStatus answerStatus,
        Set<Integer> correctChoiceNumbers,
        Set<String> acceptedSubjectiveAnswers
) {
}
