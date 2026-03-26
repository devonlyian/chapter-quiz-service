package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.adapter;

import com.quiz.chapterquizservice.submission.domain.exception.SubmissionErrorCode;
import com.quiz.chapterquizservice.submission.domain.exception.SubmissionException;
import com.quiz.chapterquizservice.submission.domain.model.QuizSubmissionRecord;
import com.quiz.chapterquizservice.submission.domain.port.QuizSubmissionRepository;
import com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.entity.QuizSubmissionEntity;
import com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.repository.QuizSubmissionJpaRepository;
import java.util.Locale;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
public class QuizSubmissionPersistenceAdapter implements QuizSubmissionRepository {

    private final QuizSubmissionJpaRepository quizSubmissionJpaRepository;

    public QuizSubmissionPersistenceAdapter(QuizSubmissionJpaRepository quizSubmissionJpaRepository) {
        this.quizSubmissionJpaRepository = quizSubmissionJpaRepository;
    }

    @Override
    public boolean existsByUserIdAndProblemId(long userId, long problemId) {
        return quizSubmissionJpaRepository.existsByUserIdAndProblemId(userId, problemId);
    }

    @Override
    public java.util.Optional<QuizSubmissionRecord> findByUserIdAndProblemId(long userId, long problemId) {
        return quizSubmissionJpaRepository.findByUserIdAndProblemId(userId, problemId).map(this::toRecord);
    }

    @Override
    public QuizSubmissionRecord save(QuizSubmissionRecord record) {
        try {
            QuizSubmissionEntity saved = quizSubmissionJpaRepository.save(new QuizSubmissionEntity(
                    record.userId(),
                    record.chapterId(),
                    record.problemId(),
                    record.answerStatus(),
                    record.selectedChoiceNumbers(),
                    record.subjectiveAnswer(),
                    record.submittedAt()
            ));
            return toRecord(saved);
        } catch (DataIntegrityViolationException exception) {
            if (isDuplicateSubmissionViolation(exception)) {
                throw new SubmissionException(
                        SubmissionErrorCode.DUPLICATE_SUBMISSION,
                        record.problemId(),
                        record.userId()
                );
            }
            throw exception;
        }
    }

    private boolean isDuplicateSubmissionViolation(DataIntegrityViolationException exception) {
        Throwable current = exception;
        while (current != null) {
            String message = current.getMessage();
            if (message != null && message.toLowerCase(Locale.ROOT).contains("uk_submission_user_problem")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }

    private QuizSubmissionRecord toRecord(QuizSubmissionEntity entity) {
        return new QuizSubmissionRecord(
                entity.getId(),
                entity.getUserId(),
                entity.getChapterId(),
                entity.getProblemId(),
                entity.getAnswerStatus(),
                Set.copyOf(entity.getSelectedChoiceNumbers()),
                entity.getSubjectiveAnswer(),
                entity.getSubmittedAt()
        );
    }

}
