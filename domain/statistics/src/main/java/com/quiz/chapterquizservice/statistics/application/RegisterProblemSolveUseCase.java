package com.quiz.chapterquizservice.statistics.application;

public interface RegisterProblemSolveUseCase {

    void registerSolvedProblem(long problemId, boolean correct);
}
