package com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.repository;

import static com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity.QProblemEntity.problemEntity;

import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;

public class ProblemJpaRepositoryImpl implements ProblemQuerydslRepository {

    private final JPAQueryFactory queryFactory;

    public ProblemJpaRepositoryImpl(JPAQueryFactory queryFactory) {
        this.queryFactory = queryFactory;
    }

    @Override
    public List<Long> findProblemIdsByChapter(long chapterId, Long excludedProblemId) {
        return queryFactory
                .select(problemEntity.id)
                .from(problemEntity)
                .where(
                        problemEntity.chapter.id.eq(chapterId),
                        excludedProblemId == null ? null : problemEntity.id.ne(excludedProblemId)
                )
                .orderBy(problemEntity.id.asc())
                .fetch();
    }

}
