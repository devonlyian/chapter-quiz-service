package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository;

import static com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity.QProblemEntity.problemEntity;
import static com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.entity.QQuizSubmissionEntity.quizSubmissionEntity;

import com.querydsl.jpa.JPAExpressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;

public class QuizSubmissionJpaRepositoryImpl implements QuizSubmissionQuerydslRepository {

    private final JPAQueryFactory queryFactory;

    public QuizSubmissionJpaRepositoryImpl(JPAQueryFactory queryFactory) {
        this.queryFactory = queryFactory;
    }

    @Override
    public List<Long> findUnsolvedProblemIdsByChapterIdAndUserId(long chapterId, long userId, Long excludedProblemId) {
        return queryFactory
                .select(problemEntity.id)
                .from(problemEntity)
                .where(
                        problemEntity.chapter.id.eq(chapterId),
                        excludedProblemId == null ? null : problemEntity.id.ne(excludedProblemId),
                        JPAExpressions.selectOne()
                                .from(quizSubmissionEntity)
                                .where(
                                        quizSubmissionEntity.problemId.eq(problemEntity.id),
                                        quizSubmissionEntity.userId.eq(userId)
                                )
                                .notExists()
                )
                .orderBy(problemEntity.id.asc())
                .fetch();
    }

}
