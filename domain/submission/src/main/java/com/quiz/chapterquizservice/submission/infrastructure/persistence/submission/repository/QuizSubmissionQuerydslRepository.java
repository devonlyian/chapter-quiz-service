package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository;

import java.util.List;

public interface QuizSubmissionQuerydslRepository {

    List<Long> findUnsolvedProblemIdsByChapterIdAndUserId(long chapterId, long userId, Long excludedProblemId);

}
