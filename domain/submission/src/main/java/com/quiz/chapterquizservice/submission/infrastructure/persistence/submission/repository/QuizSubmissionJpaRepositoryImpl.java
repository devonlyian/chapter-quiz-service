package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository;

import static com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity.QProblemEntity.problemEntity;
import static com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.entity.QQuizSubmissionEntity.quizSubmissionEntity;

import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import com.querydsl.core.types.dsl.BooleanExpression;
import java.util.Optional;

public class QuizSubmissionJpaRepositoryImpl implements QuizSubmissionQuerydslRepository {

    private final JPAQueryFactory queryFactory;

    public QuizSubmissionJpaRepositoryImpl(JPAQueryFactory queryFactory) {
        this.queryFactory = queryFactory;
    }

    @Override
    public long countUnsolvedProblemsByChapterIdAndUserId(long chapterId, long userId, Long excludedProblemId) {
        Long count = queryFactory
                .select(problemEntity.count())
                .from(problemEntity)
                .where(
                        problemEntity.chapter.id.eq(chapterId),
                        excludedProblem(excludedProblemId),
                        unsolvedByUser(userId)
                )
                .fetchOne();
        return count == null ? 0L : count;
    }

    @Override
    public Optional<Long> findUnsolvedProblemIdByChapterIdAndUserId(
            long chapterId,
            long userId,
            Long excludedProblemId,
            long offset
    ) {
        return Optional.ofNullable(queryFactory
                .select(problemEntity.id)
                .from(problemEntity)
                .where(
                        problemEntity.chapter.id.eq(chapterId),
                        excludedProblem(excludedProblemId),
                        unsolvedByUser(userId)
                )
                .orderBy(problemEntity.id.asc())
                .offset(offset)
                .limit(1)
                .fetchOne());
    }

    private BooleanExpression excludedProblem(Long excludedProblemId) {
        return excludedProblemId == null ? null : problemEntity.id.ne(excludedProblemId);
    }

    private BooleanExpression unsolvedByUser(long userId) {
        return JPAExpressions.selectOne()
                .from(quizSubmissionEntity)
                .where(
                        quizSubmissionEntity.problemId.eq(problemEntity.id),
                        quizSubmissionEntity.userId.eq(userId)
                )
                .notExists();
    }

}
