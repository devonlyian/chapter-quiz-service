package com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.entity.ProblemStatisticsEntity;
import com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.repository.ProblemStatisticsJpaRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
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
        ProblemStatisticsEntity entity = new ProblemStatisticsEntity(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        adapter.registerSolvedProblem(1L, false);

        ArgumentCaptor<ProblemStatisticsEntity> captor = ArgumentCaptor.forClass(ProblemStatisticsEntity.class);
        verify(repository).save(captor.capture());
        assertEquals(1L, captor.getValue().getSolvedUserCount());
        assertEquals(0L, captor.getValue().getCorrectUserCount());
    }
}
