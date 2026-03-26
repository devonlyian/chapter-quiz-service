package com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.repository;

import com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.entity.ProblemStatisticsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemStatisticsJpaRepository extends JpaRepository<ProblemStatisticsEntity, Long> {
}
