package com.quiz.chapterquizservice.api.quiz.response;

import com.quiz.chapterquizservice.problem.domain.model.ProblemType;
import java.util.List;

public record RandomProblemResponse(
        long chapterId,
        long problemId,
        ProblemType problemType,
        String content,
        List<ProblemChoiceResponse> choices,
        Integer answerCorrectRate
) {
}
