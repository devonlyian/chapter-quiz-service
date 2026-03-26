package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository.QuizSubmissionJpaRepository;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class SolvedProblemReaderAdapterTest {

    private final QuizSubmissionJpaRepository repository = Mockito.mock(QuizSubmissionJpaRepository.class);
    private final SolvedProblemReaderAdapter adapter = new SolvedProblemReaderAdapter(repository);

    @Test
    void findSolvedProblemIdsReturnsSetFromRepository() {
        when(repository.findSolvedProblemIdsByChapterIdAndUserId(1L, 2L)).thenReturn(List.of(10L, 20L, 10L));

        Set<Long> result = adapter.findSolvedProblemIds(1L, 2L);

        assertEquals(Set.of(10L, 20L), result);
    }
}
