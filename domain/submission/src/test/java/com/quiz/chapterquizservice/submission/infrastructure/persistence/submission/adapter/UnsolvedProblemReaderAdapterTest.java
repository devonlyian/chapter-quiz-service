package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository.QuizSubmissionJpaRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class UnsolvedProblemReaderAdapterTest {

    private final QuizSubmissionJpaRepository repository = Mockito.mock(QuizSubmissionJpaRepository.class);
    private final UnsolvedProblemReaderAdapter adapter = new UnsolvedProblemReaderAdapter(repository);

    @Test
    void countUnsolvedProblemsDelegatesToRepository() {
        when(repository.countUnsolvedProblemsByChapterIdAndUserId(1L, 2L, 3L)).thenReturn(2L);

        long result = adapter.countUnsolvedProblems(1L, 2L, 3L);

        assertEquals(2L, result);
        verify(repository).countUnsolvedProblemsByChapterIdAndUserId(1L, 2L, 3L);
    }

    @Test
    void findUnsolvedProblemIdDelegatesToRepository() {
        when(repository.findUnsolvedProblemIdByChapterIdAndUserId(1L, 2L, 3L, 1L)).thenReturn(Optional.of(20L));

        Optional<Long> result = adapter.findUnsolvedProblemId(1L, 2L, 3L, 1L);

        assertTrue(result.isPresent());
        assertEquals(20L, result.get());
        verify(repository).findUnsolvedProblemIdByChapterIdAndUserId(1L, 2L, 3L, 1L);
    }
}
