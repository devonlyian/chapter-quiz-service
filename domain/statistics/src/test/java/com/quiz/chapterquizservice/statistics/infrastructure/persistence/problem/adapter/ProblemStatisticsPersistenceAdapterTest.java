package com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.entity.ProblemStatisticsEntity;
import com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.repository.ProblemStatisticsJpaRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

class ProblemStatisticsPersistenceAdapterTest {

    private final ProblemStatisticsJpaRepository repository = Mockito.mock(ProblemStatisticsJpaRepository.class);
    private final ProblemStatisticsPersistenceAdapter adapter = new ProblemStatisticsPersistenceAdapter(repository);

    @Test
    void getRoundedCorrectRateReturnsRoundedValueWhenThirtyOrMoreUsersSolved() {
        ProblemStatisticsEntity entity = new ProblemStatisticsEntity(1L);
        ReflectionTestUtils.setField(entity, "solvedUserCount", 30L);
        ReflectionTestUtils.setField(entity, "correctUserCount", 20L);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        Integer result = adapter.getRoundedCorrectRate(1L);

        assertEquals(67, result);
    }

    @Test
    void getRoundedCorrectRateReturnsNullWhenSolvedCountIsBelowThirty() {
        ProblemStatisticsEntity entity = new ProblemStatisticsEntity(1L);
        ReflectionTestUtils.setField(entity, "solvedUserCount", 29L);
        ReflectionTestUtils.setField(entity, "correctUserCount", 29L);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        Integer result = adapter.getRoundedCorrectRate(1L);

        assertNull(result);
    }

    @Test
    void registerSolvedProblemCountsPartialAnswersAsIncorrect() {
        when(repository.incrementSolvedCounts(1L, 0L)).thenReturn(1);

        adapter.registerSolvedProblem(1L, false);

        verify(repository).incrementSolvedCounts(1L, 0L);
    }

    @Test
    void registerSolvedProblemCreatesStatisticsWhenItDoesNotExist() {
        when(repository.incrementSolvedCounts(1L, 1L)).thenReturn(0);

        adapter.registerSolvedProblem(1L, true);

        ArgumentCaptor<ProblemStatisticsEntity> captor = ArgumentCaptor.forClass(ProblemStatisticsEntity.class);
        verify(repository).saveAndFlush(captor.capture());
        assertEquals(1L, captor.getValue().getSolvedUserCount());
        assertEquals(1L, captor.getValue().getCorrectUserCount());
    }

    @Test
    void registerSolvedProblemRetriesIncrementWhenConcurrentInsertOccurs() {
        when(repository.incrementSolvedCounts(1L, 1L)).thenReturn(0, 1);
        when(repository.saveAndFlush(any(ProblemStatisticsEntity.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate key"));

        adapter.registerSolvedProblem(1L, true);

        verify(repository, Mockito.times(2)).incrementSolvedCounts(1L, 1L);
    }
}
