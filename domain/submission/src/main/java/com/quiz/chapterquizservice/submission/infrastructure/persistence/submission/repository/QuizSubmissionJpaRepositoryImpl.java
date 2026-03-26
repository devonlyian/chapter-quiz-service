package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository;

import static com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.entity.QQuizSubmissionEntity.quizSubmissionEntity;

import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;

public class QuizSubmissionJpaRepositoryImpl implements QuizSubmissionQuerydslRepository {

    private final JPAQueryFactory queryFactory;

    public QuizSubmissionJpaRepositoryImpl(JPAQueryFactory queryFactory) {
        this.queryFactory = queryFactory;
    }

    @Override
    public List<Long> findSolvedProblemIdsByChapterIdAndUserId(long chapterId, long userId) {
        return queryFactory
                .select(quizSubmissionEntity.problemId)
                .from(quizSubmissionEntity)
                .where(
                        quizSubmissionEntity.chapterId.eq(chapterId),
                        quizSubmissionEntity.userId.eq(userId)
                )
                .fetch();
    }

}
