package com.quiz.chapterquizservice.application.quiz.dto;

import com.quiz.chapterquizservice.domain.problem.model.ProblemType;
import com.quiz.chapterquizservice.domain.submission.model.AnswerStatus;
import java.util.Set;

public record SubmissionResultView(
        long problemId,
        ProblemType problemType,
        AnswerStatus answerStatus,
        String explanation,
        Set<Integer> correctChoiceNumbers,
        Set<String> acceptedSubjectiveAnswers
) {
}
