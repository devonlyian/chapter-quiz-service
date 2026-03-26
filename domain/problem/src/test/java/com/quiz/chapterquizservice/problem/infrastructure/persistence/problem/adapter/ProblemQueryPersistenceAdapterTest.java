package com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quiz.chapterquizservice.problem.domain.model.ProblemType;
import com.quiz.chapterquizservice.problem.infrastructure.persistence.chapter.entity.ChapterEntity;
import com.quiz.chapterquizservice.problem.infrastructure.persistence.chapter.repository.ChapterJpaRepository;
import com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity.PresentedProblemEntity;
import com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity.ProblemChoiceEntity;
import com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity.ProblemEntity;
import com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.repository.PresentedProblemJpaRepository;
import com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.repository.ProblemJpaRepository;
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
class ProblemQueryPersistenceAdapterTest {

    @Mock
    private ChapterJpaRepository chapterJpaRepository;

    @Mock
    private ProblemJpaRepository problemJpaRepository;

    @Mock
    private PresentedProblemJpaRepository presentedProblemJpaRepository;

    private ProblemQueryPersistenceAdapter problemQueryPersistenceAdapter;
    private PresentedProblemPersistenceAdapter presentedProblemPersistenceAdapter;

    @BeforeEach
    void setUp() {
        problemQueryPersistenceAdapter = new ProblemQueryPersistenceAdapter(chapterJpaRepository, problemJpaRepository);
        presentedProblemPersistenceAdapter = new PresentedProblemPersistenceAdapter(presentedProblemJpaRepository);
    }

    @Test
    void saveLastPresentedProblemUpdatesExistingState() {
        PresentedProblemEntity state = new PresentedProblemEntity(1L, 2L, 3L);
        when(presentedProblemJpaRepository.findByChapterIdAndUserId(1L, 2L)).thenReturn(Optional.of(state));

        presentedProblemPersistenceAdapter.saveLastPresentedProblem(1L, 2L, 4L);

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

        var result = problemQueryPersistenceAdapter.findById(10L);

        assertTrue(result.isPresent());
        assertEquals(10L, result.get().id());
        assertEquals(1L, result.get().chapterId());
        assertEquals("content", result.get().content());
        assertEquals(Set.of(2), result.get().correctChoiceNumbers());
        assertEquals("A", result.get().choices().get(0).content());
    }

    @Test
    void existsChapterDelegatesToRepository() {
        when(chapterJpaRepository.existsById(1L)).thenReturn(true);

        boolean result = problemQueryPersistenceAdapter.existsChapter(1L);

        assertTrue(result);
    }

    @Test
    void findProblemIdsByChapterDelegatesToRepository() {
        when(problemJpaRepository.findProblemIdsByChapter(1L, 3L)).thenReturn(List.of(1L, 2L));

        List<Long> result = problemQueryPersistenceAdapter.findProblemIdsByChapter(1L, 3L);

        assertEquals(List.of(1L, 2L), result);
    }
}
