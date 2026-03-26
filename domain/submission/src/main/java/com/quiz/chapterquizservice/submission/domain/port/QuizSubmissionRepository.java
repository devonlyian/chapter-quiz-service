package com.quiz.chapterquizservice.submission.domain.port;

import com.quiz.chapterquizservice.submission.domain.model.QuizSubmissionRecord;
import java.util.Optional;

public interface QuizSubmissionRepository {

    boolean existsByUserIdAndProblemId(long userId, long problemId);

    Optional<QuizSubmissionRecord> findByUserIdAndProblemId(long userId, long problemId);

    QuizSubmissionRecord save(QuizSubmissionRecord record);

}
