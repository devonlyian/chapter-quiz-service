package com.quiz.chapterquizservice.problem.domain.port;

import java.util.Set;

public interface SolvedProblemReader {

    Set<Long> findSolvedProblemIds(long chapterId, long userId);
}
