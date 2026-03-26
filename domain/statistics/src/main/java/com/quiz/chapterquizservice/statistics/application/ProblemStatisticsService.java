package com.quiz.chapterquizservice.statistics.application;

import com.quiz.chapterquizservice.statistics.domain.port.ProblemStatisticsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProblemStatisticsService implements GetProblemCorrectRateUseCase, RegisterProblemSolveUseCase {

    private final ProblemStatisticsRepository problemStatisticsRepository;

    public ProblemStatisticsService(ProblemStatisticsRepository problemStatisticsRepository) {
        this.problemStatisticsRepository = problemStatisticsRepository;
    }

    @Override
    public Integer getCorrectRate(long problemId) {
        return problemStatisticsRepository.getRoundedCorrectRate(problemId);
    }

    @Override
    @Transactional
    public void registerSolvedProblem(long problemId, boolean correct) {
        problemStatisticsRepository.registerSolvedProblem(problemId, correct);
    }
}
