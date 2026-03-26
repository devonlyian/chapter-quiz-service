package com.quiz.chapterquizservice.problem.domain.port;

import java.util.List;

public interface UnsolvedProblemReader {

    List<Long> findUnsolvedProblemIds(long chapterId, long userId, Long excludedProblemId);
}
