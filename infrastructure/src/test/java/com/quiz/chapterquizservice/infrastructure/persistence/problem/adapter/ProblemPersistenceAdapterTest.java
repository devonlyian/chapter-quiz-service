package com.quiz.chapterquizservice.infrastructure.persistence.problem.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quiz.chapterquizservice.domain.problem.model.ProblemType;
import com.quiz.chapterquizservice.infrastructure.persistence.chapter.entity.ChapterEntity;
import com.quiz.chapterquizservice.infrastructure.persistence.chapter.repository.ChapterJpaRepository;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.entity.PresentedProblemEntity;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.entity.ProblemChoiceEntity;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.entity.ProblemEntity;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.entity.ProblemStatisticsEntity;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.repository.PresentedProblemJpaRepository;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.repository.ProblemJpaRepository;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.repository.ProblemStatisticsJpaRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ProblemPersistenceAdapterTest {

    @Mock
    private ChapterJpaRepository chapterJpaRepository;

    @Mock
    private ProblemJpaRepository problemJpaRepository;

    @Mock
    private ProblemStatisticsJpaRepository problemStatisticsJpaRepository;

    @Mock
    private PresentedProblemJpaRepository presentedProblemJpaRepository;

    private ProblemPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new ProblemPersistenceAdapter(
                chapterJpaRepository,
                problemJpaRepository,
                problemStatisticsJpaRepository,
                presentedProblemJpaRepository
        );
    }

    @Test
    void getRoundedCorrectRateReturnsRoundedValueWhenThirtyOrMoreUsersSolved() {
        ProblemStatisticsEntity entity = new ProblemStatisticsEntity(1L);
        ReflectionTestUtils.setField(entity, "solvedUserCount", 30L);
        ReflectionTestUtils.setField(entity, "correctUserCount", 20L);
        when(problemStatisticsJpaRepository.findById(1L)).thenReturn(Optional.of(entity));

        Integer result = adapter.getRoundedCorrectRate(1L);

        assertEquals(67, result);
    }

    @Test
    void getRoundedCorrectRateReturnsNullWhenSolvedCountIsBelowThirty() {
        ProblemStatisticsEntity entity = new ProblemStatisticsEntity(1L);
        ReflectionTestUtils.setField(entity, "solvedUserCount", 29L);
        ReflectionTestUtils.setField(entity, "correctUserCount", 29L);
        when(problemStatisticsJpaRepository.findById(1L)).thenReturn(Optional.of(entity));

        Integer result = adapter.getRoundedCorrectRate(1L);

        assertNull(result);
    }

    @Test
    void saveLastPresentedProblemUpdatesExistingState() {
        PresentedProblemEntity state = new PresentedProblemEntity(1L, 2L, 3L);
        when(presentedProblemJpaRepository.findByChapterIdAndUserId(1L, 2L)).thenReturn(Optional.of(state));

        adapter.saveLastPresentedProblem(1L, 2L, 4L);

        ArgumentCaptor<PresentedProblemEntity> captor = ArgumentCaptor.forClass(PresentedProblemEntity.class);
        verify(presentedProblemJpaRepository).save(captor.capture());
        assertEquals(4L, captor.getValue().getProblemId());
    }

    @Test
    void findByIdMapsEntityToProblemSnapshot() {
        ChapterEntity chapter = new ChapterEntity(1L, "Java Basics");
        ProblemEntity problem = new ProblemEntity(chapter, "content", "explanation", ProblemType.OBJECTIVE);
        ReflectionTestUtils.setField(problem, "id", 10L);
        ReflectionTestUtils.setField(problem, "choices", List.of(
                new ProblemChoiceEntity(problem, 1, "A"),
                new ProblemChoiceEntity(problem, 2, "B")
        ));
        ReflectionTestUtils.setField(problem, "correctChoiceNumbers", new LinkedHashSet<>(List.of(2)));
        ReflectionTestUtils.setField(problem, "acceptedSubjectiveAnswers", new LinkedHashSet<>(List.of("answer")));
        when(problemJpaRepository.findById(10L)).thenReturn(Optional.of(problem));

        var result = adapter.findById(10L);

        assertTrue(result.isPresent());
        assertEquals(10L, result.get().id());
        assertEquals(1L, result.get().chapterId());
        assertEquals("content", result.get().content());
        assertEquals(Set.of(2), result.get().correctChoiceNumbers());
        assertEquals("A", result.get().choices().get(0).content());
    }

}
