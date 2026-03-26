package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.adapter;

import com.quiz.chapterquizservice.problem.domain.port.SolvedProblemReader;
import com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository.QuizSubmissionJpaRepository;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class SolvedProblemReaderAdapter implements SolvedProblemReader {

    private final QuizSubmissionJpaRepository quizSubmissionJpaRepository;

    public SolvedProblemReaderAdapter(QuizSubmissionJpaRepository quizSubmissionJpaRepository) {
        this.quizSubmissionJpaRepository = quizSubmissionJpaRepository;
    }

    @Override
    public Set<Long> findSolvedProblemIds(long chapterId, long userId) {
        return Set.copyOf(quizSubmissionJpaRepository.findSolvedProblemIdsByChapterIdAndUserId(chapterId, userId));
    }
}
