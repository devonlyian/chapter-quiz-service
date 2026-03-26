package com.quiz.chapterquizservice.application.quiz.dto;

import com.quiz.chapterquizservice.domain.problem.model.ProblemType;
import java.util.List;

public record RandomProblemView(
        long chapterId,
        long problemId,
        ProblemType problemType,
        String content,
        List<ProblemChoiceView> choices,
        Integer answerCorrectRate
) {
}
