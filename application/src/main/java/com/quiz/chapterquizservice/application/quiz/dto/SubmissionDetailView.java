package com.quiz.chapterquizservice.application.quiz.dto;

import com.quiz.chapterquizservice.domain.problem.model.ProblemType;
import com.quiz.chapterquizservice.domain.submission.model.AnswerStatus;
import java.util.List;
import java.util.Set;

public record SubmissionDetailView(
        long problemId,
        long chapterId,
        ProblemType problemType,
        String content,
        List<ProblemChoiceView> choices,
        AnswerStatus answerStatus,
        String explanation,
        Set<Integer> correctChoiceNumbers,
        Set<String> acceptedSubjectiveAnswers,
        Set<Integer> selectedChoiceNumbers,
        String subjectiveAnswer,
        Integer answerCorrectRate
) {
}
