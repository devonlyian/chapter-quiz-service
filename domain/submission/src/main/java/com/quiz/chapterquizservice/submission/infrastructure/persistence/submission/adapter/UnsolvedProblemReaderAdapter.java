package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.adapter;

import com.quiz.chapterquizservice.problem.domain.port.UnsolvedProblemReader;
import com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository.QuizSubmissionJpaRepository;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class UnsolvedProblemReaderAdapter implements UnsolvedProblemReader {

    private final QuizSubmissionJpaRepository quizSubmissionJpaRepository;

    public UnsolvedProblemReaderAdapter(QuizSubmissionJpaRepository quizSubmissionJpaRepository) {
        this.quizSubmissionJpaRepository = quizSubmissionJpaRepository;
    }

    @Override
    public List<Long> findUnsolvedProblemIds(long chapterId, long userId, Long excludedProblemId) {
        return quizSubmissionJpaRepository.findUnsolvedProblemIdsByChapterIdAndUserId(chapterId, userId, excludedProblemId);
    }
}
