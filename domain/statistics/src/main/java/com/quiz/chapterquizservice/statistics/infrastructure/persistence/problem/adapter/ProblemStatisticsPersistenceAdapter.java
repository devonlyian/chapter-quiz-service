package com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.adapter;

import com.quiz.chapterquizservice.statistics.domain.port.ProblemStatisticsRepository;
import com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.entity.ProblemStatisticsEntity;
import com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.repository.ProblemStatisticsJpaRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
public class ProblemStatisticsPersistenceAdapter implements ProblemStatisticsRepository {

    private final ProblemStatisticsJpaRepository statisticsJpaRepository;

    public ProblemStatisticsPersistenceAdapter(ProblemStatisticsJpaRepository statisticsJpaRepository) {
        this.statisticsJpaRepository = statisticsJpaRepository;
    }

    @Override
    public Integer getRoundedCorrectRate(long problemId) {
        return statisticsJpaRepository.findById(problemId)
                .filter(stats -> stats.getSolvedUserCount() >= 30)
                .map(stats -> (int) Math.round((double) stats.getCorrectUserCount() * 100 / stats.getSolvedUserCount()))
                .orElse(null);
    }

    @Override
    public void registerSolvedProblem(long problemId, boolean correct) {
        long correctIncrement = correct ? 1L : 0L;
        int updatedRows = statisticsJpaRepository.incrementSolvedCounts(problemId, correctIncrement);
        if (updatedRows > 0) {
            return;
        }

        ProblemStatisticsEntity statistics = new ProblemStatisticsEntity(problemId);
        statistics.registerSolve(correct);
        try {
            statisticsJpaRepository.saveAndFlush(statistics);
        } catch (DataIntegrityViolationException exception) {
            statisticsJpaRepository.incrementSolvedCounts(problemId, correctIncrement);
        }
    }
}
