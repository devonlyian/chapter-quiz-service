package com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.repository;

import com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity.ProblemEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemJpaRepository extends JpaRepository<ProblemEntity, Long>, ProblemQuerydslRepository {
}
