package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository;

import com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.entity.QuizSubmissionEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizSubmissionJpaRepository extends JpaRepository<QuizSubmissionEntity, Long>, QuizSubmissionQuerydslRepository {

    boolean existsByUserIdAndProblemId(long userId, long problemId);

    Optional<QuizSubmissionEntity> findByUserIdAndProblemId(long userId, long problemId);

}
