package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository;

import java.util.Optional;

public interface QuizSubmissionQuerydslRepository {

    long countUnsolvedProblemsByChapterIdAndUserId(long chapterId, long userId, Long excludedProblemId);

    Optional<Long> findUnsolvedProblemIdByChapterIdAndUserId(long chapterId, long userId, Long excludedProblemId, long offset);

}
