package com.quiz.chapterquizservice.statistics.domain.port;

public interface ProblemStatisticsRepository {

    Integer getRoundedCorrectRate(long problemId);

    void registerSolvedProblem(long problemId, boolean correct);

}
