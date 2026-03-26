package com.quiz.chapterquizservice.submission.application.dto;

import com.quiz.chapterquizservice.problem.application.dto.ProblemChoiceView;
import com.quiz.chapterquizservice.problem.domain.model.ProblemType;
import com.quiz.chapterquizservice.submission.domain.model.AnswerStatus;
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
