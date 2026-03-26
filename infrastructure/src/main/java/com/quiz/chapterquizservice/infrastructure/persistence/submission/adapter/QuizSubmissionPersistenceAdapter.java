package com.quiz.chapterquizservice.infrastructure.persistence.submission.adapter;

import com.quiz.chapterquizservice.domain.submission.model.QuizSubmissionRecord;
import com.quiz.chapterquizservice.domain.submission.port.QuizSubmissionRepository;
import java.util.Set;
import com.quiz.chapterquizservice.domain.submission.exception.SubmissionErrorCode;
import com.quiz.chapterquizservice.domain.submission.exception.SubmissionException;
import com.quiz.chapterquizservice.infrastructure.persistence.submission.entity.QuizSubmissionEntity;
import com.quiz.chapterquizservice.infrastructure.persistence.submission.repository.QuizSubmissionJpaRepository;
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
            throw new SubmissionException(
                    SubmissionErrorCode.DUPLICATE_SUBMISSION,
                    record.problemId(),
                    record.userId()
            );
        }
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
