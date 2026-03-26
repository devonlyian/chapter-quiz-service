package com.quiz.chapterquizservice.infrastructure.persistence.problem.repository;

import com.quiz.chapterquizservice.infrastructure.persistence.problem.entity.ProblemStatisticsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemStatisticsJpaRepository extends JpaRepository<ProblemStatisticsEntity, Long> {
}
