package com.quiz.chapterquizservice.problem.domain.model;

import java.util.List;
import java.util.Set;

public record ProblemSnapshot(
        long id,
        long chapterId,
        String content,
        String explanation,
        ProblemType problemType,
        List<ProblemChoice> choices,
        Set<Integer> correctChoiceNumbers,
        Set<String> acceptedSubjectiveAnswers
) {
}
