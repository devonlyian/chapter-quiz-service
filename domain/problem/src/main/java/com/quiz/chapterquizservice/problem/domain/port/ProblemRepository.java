package com.quiz.chapterquizservice.problem.domain.port;

import com.quiz.chapterquizservice.problem.domain.model.ProblemSnapshot;
import java.util.List;
import java.util.Optional;

public interface ProblemRepository {

    boolean existsChapter(long chapterId);

    List<Long> findProblemIdsByChapter(long chapterId, Long excludedProblemId);

    Optional<ProblemSnapshot> findById(long problemId);

}
