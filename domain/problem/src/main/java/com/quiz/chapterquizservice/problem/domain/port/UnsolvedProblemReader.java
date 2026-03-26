package com.quiz.chapterquizservice.problem.domain.port;

import java.util.Optional;

public interface UnsolvedProblemReader {

    long countUnsolvedProblems(long chapterId, long userId, Long excludedProblemId);

    Optional<Long> findUnsolvedProblemId(long chapterId, long userId, Long excludedProblemId, long offset);
}
