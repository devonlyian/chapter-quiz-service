package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.adapter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quiz.chapterquizservice.submission.domain.exception.SubmissionException;
import com.quiz.chapterquizservice.submission.domain.model.AnswerStatus;
import com.quiz.chapterquizservice.submission.domain.model.QuizSubmissionRecord;
import com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.entity.QuizSubmissionEntity;
import com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository.QuizSubmissionJpaRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

class QuizSubmissionPersistenceAdapterTest {

    private final QuizSubmissionJpaRepository repository = Mockito.mock(QuizSubmissionJpaRepository.class);
    private final QuizSubmissionPersistenceAdapter adapter = new QuizSubmissionPersistenceAdapter(repository);

    @Test
    void saveConvertsUniqueConstraintViolationToSubmissionException() {
        when(repository.save(any())).thenThrow(new DataIntegrityViolationException("duplicate key uk_submission_user_problem"));

        QuizSubmissionRecord record = new QuizSubmissionRecord(
                0L,
                99L,
                1L,
                10L,
                AnswerStatus.CORRECT,
                Set.of(1),
                null,
                Instant.now()
        );

        assertThrows(SubmissionException.class, () -> adapter.save(record));
    }

    @Test
    void saveRethrowsNonDuplicateDataIntegrityViolation() {
        when(repository.save(any())).thenThrow(new DataIntegrityViolationException("value too long for column subjective_answer"));

        QuizSubmissionRecord record = new QuizSubmissionRecord(
                0L,
                99L,
                1L,
                10L,
                AnswerStatus.CORRECT,
                Set.of(),
                "x".repeat(1001),
                Instant.now()
        );

        assertThrows(DataIntegrityViolationException.class, () -> adapter.save(record));
    }

    @Test
    void existsByUserIdAndProblemIdDelegatesToRepository() {
        when(repository.existsByUserIdAndProblemId(1L, 2L)).thenReturn(true);

        boolean result = adapter.existsByUserIdAndProblemId(1L, 2L);

        assertTrue(result);
        verify(repository).existsByUserIdAndProblemId(1L, 2L);
    }

    @Test
    void findByUserIdAndProblemIdMapsEntityToRecord() {
        Instant submittedAt = Instant.now();
        QuizSubmissionEntity entity = new QuizSubmissionEntity(
                7L,
                3L,
                11L,
                AnswerStatus.PARTIAL,
                Set.of(1, 3),
                null,
                submittedAt
        );
        ReflectionTestUtils.setField(entity, "id", 21L);
        when(repository.findByUserIdAndProblemId(7L, 11L)).thenReturn(Optional.of(entity));

        Optional<QuizSubmissionRecord> result = adapter.findByUserIdAndProblemId(7L, 11L);

        assertTrue(result.isPresent());
        assertEquals(21L, result.get().id());
        assertEquals(7L, result.get().userId());
        assertEquals(3L, result.get().chapterId());
        assertEquals(11L, result.get().problemId());
        assertEquals(AnswerStatus.PARTIAL, result.get().answerStatus());
        assertEquals(Set.of(1, 3), result.get().selectedChoiceNumbers());
        assertEquals(submittedAt, result.get().submittedAt());
    }

}
