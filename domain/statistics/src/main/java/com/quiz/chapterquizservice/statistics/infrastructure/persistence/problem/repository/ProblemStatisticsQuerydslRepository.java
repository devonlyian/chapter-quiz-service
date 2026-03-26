package com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.repository;

public interface ProblemStatisticsQuerydslRepository {

    int incrementSolvedCounts(long problemId, long correctIncrement);

}
