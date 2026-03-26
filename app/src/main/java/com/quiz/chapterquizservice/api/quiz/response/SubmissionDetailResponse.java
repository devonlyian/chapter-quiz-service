package com.quiz.chapterquizservice.api.quiz.response;

import com.quiz.chapterquizservice.problem.domain.model.ProblemType;
import com.quiz.chapterquizservice.submission.domain.model.AnswerStatus;
import java.util.List;
import java.util.Set;

public record SubmissionDetailResponse(
        long problemId,
        long chapterId,
        ProblemType problemType,
        String content,
        List<ProblemChoiceResponse> choices,
        AnswerStatus answerStatus,
        String explanation,
        Set<Integer> correctChoiceNumbers,
        Set<String> acceptedSubjectiveAnswers,
        Set<Integer> selectedChoiceNumbers,
        String subjectiveAnswer,
        Integer answerCorrectRate
) {
}
