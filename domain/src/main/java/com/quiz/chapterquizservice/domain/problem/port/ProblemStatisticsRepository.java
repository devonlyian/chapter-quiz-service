package com.quiz.chapterquizservice.domain.problem.port;

import com.quiz.chapterquizservice.domain.submission.model.AnswerStatus;

public interface ProblemStatisticsRepository {

    Integer getRoundedCorrectRate(long problemId);

    void registerSolvedProblem(long problemId, AnswerStatus answerStatus);

}
