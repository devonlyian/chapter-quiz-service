package com.quiz.chapterquizservice.infrastructure.persistence.submission.repository;

import com.quiz.chapterquizservice.infrastructure.persistence.submission.entity.QuizSubmissionEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizSubmissionJpaRepository extends JpaRepository<QuizSubmissionEntity, Long> {

    boolean existsByUserIdAndProblemId(long userId, long problemId);

    Optional<QuizSubmissionEntity> findByUserIdAndProblemId(long userId, long problemId);

}
