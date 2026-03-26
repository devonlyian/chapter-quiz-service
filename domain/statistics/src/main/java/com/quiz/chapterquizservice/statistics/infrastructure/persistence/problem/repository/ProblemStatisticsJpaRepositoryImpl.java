package com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.repository;

import static com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.entity.QProblemStatisticsEntity.problemStatisticsEntity;

import com.querydsl.jpa.impl.JPAQueryFactory;

public class ProblemStatisticsJpaRepositoryImpl implements ProblemStatisticsQuerydslRepository {

    private final JPAQueryFactory queryFactory;

    public ProblemStatisticsJpaRepositoryImpl(JPAQueryFactory queryFactory) {
        this.queryFactory = queryFactory;
    }

    @Override
    public int incrementSolvedCounts(long problemId, long correctIncrement) {
        return Math.toIntExact(queryFactory
                .update(problemStatisticsEntity)
                .set(problemStatisticsEntity.solvedUserCount, problemStatisticsEntity.solvedUserCount.add(1))
                .set(problemStatisticsEntity.correctUserCount, problemStatisticsEntity.correctUserCount.add(correctIncrement))
                .where(problemStatisticsEntity.problemId.eq(problemId))
                .execute());
    }

}
