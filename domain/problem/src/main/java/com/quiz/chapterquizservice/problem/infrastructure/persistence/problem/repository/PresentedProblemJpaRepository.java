package com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.repository;

import com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity.PresentedProblemEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PresentedProblemJpaRepository extends JpaRepository<PresentedProblemEntity, PresentedProblemEntity.PresentedProblemId> {

    Optional<PresentedProblemEntity> findByChapterIdAndUserId(long chapterId, long userId);

}
