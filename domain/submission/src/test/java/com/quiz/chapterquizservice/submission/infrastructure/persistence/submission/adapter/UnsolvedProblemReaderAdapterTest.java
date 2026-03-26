package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository.QuizSubmissionJpaRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class UnsolvedProblemReaderAdapterTest {

    private final QuizSubmissionJpaRepository repository = Mockito.mock(QuizSubmissionJpaRepository.class);
    private final UnsolvedProblemReaderAdapter adapter = new UnsolvedProblemReaderAdapter(repository);

    @Test
    void findUnsolvedProblemIdsDelegatesToRepository() {
        when(repository.findUnsolvedProblemIdsByChapterIdAndUserId(1L, 2L, 3L)).thenReturn(List.of(10L, 20L));

        List<Long> result = adapter.findUnsolvedProblemIds(1L, 2L, 3L);

        assertEquals(List.of(10L, 20L), result);
        verify(repository).findUnsolvedProblemIdsByChapterIdAndUserId(1L, 2L, 3L);
    }
}
