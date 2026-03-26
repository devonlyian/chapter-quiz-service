package com.quiz.chapterquizservice.problem.application.dto;

import com.quiz.chapterquizservice.problem.domain.model.ProblemType;
import java.util.List;

public record RandomProblemView(
        long chapterId,
        long problemId,
        ProblemType problemType,
        String content,
        List<ProblemChoiceView> choices
) {
}
