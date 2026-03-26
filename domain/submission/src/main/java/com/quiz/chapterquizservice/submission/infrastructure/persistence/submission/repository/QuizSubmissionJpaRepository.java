package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository;

import com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.entity.QuizSubmissionEntity;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface QuizSubmissionJpaRepository extends JpaRepository<QuizSubmissionEntity, Long> {

    boolean existsByUserIdAndProblemId(long userId, long problemId);

    Optional<QuizSubmissionEntity> findByUserIdAndProblemId(long userId, long problemId);

    @Query("""
            select submission.problemId
            from QuizSubmissionEntity submission
            where submission.chapterId = :chapterId
              and submission.userId = :userId
            """)
    List<Long> findSolvedProblemIdsByChapterIdAndUserId(
            @Param("chapterId") long chapterId,
            @Param("userId") long userId
    );

}
