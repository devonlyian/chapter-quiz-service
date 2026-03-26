package com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.adapter;

import com.quiz.chapterquizservice.problem.domain.port.PresentedProblemRepository;
import com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity.PresentedProblemEntity;
import com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.repository.PresentedProblemJpaRepository;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class PresentedProblemPersistenceAdapter implements PresentedProblemRepository {

    private final PresentedProblemJpaRepository presentedProblemJpaRepository;

    public PresentedProblemPersistenceAdapter(PresentedProblemJpaRepository presentedProblemJpaRepository) {
        this.presentedProblemJpaRepository = presentedProblemJpaRepository;
    }

    @Override
    public Optional<Long> findLastPresentedProblemId(long chapterId, long userId) {
        return presentedProblemJpaRepository.findByChapterIdAndUserId(chapterId, userId)
                .map(PresentedProblemEntity::getProblemId);
    }

    @Override
    public void saveLastPresentedProblem(long chapterId, long userId, long problemId) {
        PresentedProblemEntity state = presentedProblemJpaRepository.findByChapterIdAndUserId(chapterId, userId)
                .orElseGet(() -> new PresentedProblemEntity(chapterId, userId, problemId));
        state.updateProblemId(problemId);
        presentedProblemJpaRepository.save(state);
    }
}
