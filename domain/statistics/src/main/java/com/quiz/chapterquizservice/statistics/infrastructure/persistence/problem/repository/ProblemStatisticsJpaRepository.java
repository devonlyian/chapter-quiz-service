package com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.repository;

import com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.entity.ProblemStatisticsEntity;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProblemStatisticsJpaRepository extends JpaRepository<ProblemStatisticsEntity, Long> {

    @Modifying
    @Query("""
            update ProblemStatisticsEntity statistics
            set statistics.solvedUserCount = statistics.solvedUserCount + 1,
                statistics.correctUserCount = statistics.correctUserCount + :correctIncrement
            where statistics.problemId = :problemId
            """)
    int incrementSolvedCounts(
            @Param("problemId") long problemId,
            @Param("correctIncrement") long correctIncrement
    );

}
