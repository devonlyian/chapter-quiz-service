package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.adapter;

import com.quiz.chapterquizservice.problem.domain.port.UnsolvedProblemReader;
import com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository.QuizSubmissionJpaRepository;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class UnsolvedProblemReaderAdapter implements UnsolvedProblemReader {

    private final QuizSubmissionJpaRepository quizSubmissionJpaRepository;

    public UnsolvedProblemReaderAdapter(QuizSubmissionJpaRepository quizSubmissionJpaRepository) {
        this.quizSubmissionJpaRepository = quizSubmissionJpaRepository;
    }

    @Override
    public long countUnsolvedProblems(long chapterId, long userId, Long excludedProblemId) {
        return quizSubmissionJpaRepository.countUnsolvedProblemsByChapterIdAndUserId(chapterId, userId, excludedProblemId);
    }

    @Override
    public Optional<Long> findUnsolvedProblemId(long chapterId, long userId, Long excludedProblemId, long offset) {
        return quizSubmissionJpaRepository.findUnsolvedProblemIdByChapterIdAndUserId(chapterId, userId, excludedProblemId, offset);
    }
}
