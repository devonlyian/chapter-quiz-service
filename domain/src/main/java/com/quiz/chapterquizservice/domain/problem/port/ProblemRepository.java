package com.quiz.chapterquizservice.domain.problem.port;

import com.quiz.chapterquizservice.domain.problem.model.ProblemSnapshot;
import java.util.Optional;

public interface ProblemRepository {

    boolean existsChapter(long chapterId);

    Optional<ProblemSnapshot> findRandomUnsolvedProblem(long chapterId, long userId, Long excludedProblemId);

    Optional<ProblemSnapshot> findById(long problemId);

}
