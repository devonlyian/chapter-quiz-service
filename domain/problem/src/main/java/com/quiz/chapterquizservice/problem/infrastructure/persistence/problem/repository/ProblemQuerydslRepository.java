package com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.repository;

import java.util.List;

public interface ProblemQuerydslRepository {

    List<Long> findProblemIdsByChapter(long chapterId, Long excludedProblemId);

}
