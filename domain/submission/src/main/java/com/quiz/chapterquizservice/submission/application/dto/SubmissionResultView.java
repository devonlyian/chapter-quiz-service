package com.quiz.chapterquizservice.submission.application.dto;

import com.quiz.chapterquizservice.problem.domain.model.ProblemType;
import com.quiz.chapterquizservice.submission.domain.model.AnswerStatus;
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
