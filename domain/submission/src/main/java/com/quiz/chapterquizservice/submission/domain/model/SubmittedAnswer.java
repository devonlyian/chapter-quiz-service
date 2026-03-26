package com.quiz.chapterquizservice.submission.domain.model;

import java.util.Set;

public sealed interface SubmittedAnswer permits SubmittedAnswer.ObjectiveAnswer, SubmittedAnswer.SubjectiveAnswer {

    record ObjectiveAnswer(Set<Integer> choiceNumbers) implements SubmittedAnswer {
    }

    record SubjectiveAnswer(String text) implements SubmittedAnswer {
    }

}
