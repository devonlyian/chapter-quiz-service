package com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.adapter;

import com.quiz.chapterquizservice.problem.domain.model.ProblemChoice;
import com.quiz.chapterquizservice.problem.domain.model.ProblemSnapshot;
import com.quiz.chapterquizservice.problem.domain.port.ProblemRepository;
import com.quiz.chapterquizservice.problem.infrastructure.persistence.chapter.repository.ChapterJpaRepository;
import com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity.ProblemEntity;
import com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.repository.ProblemJpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ProblemQueryPersistenceAdapter implements ProblemRepository {

    private final ChapterJpaRepository chapterJpaRepository;
    private final ProblemJpaRepository problemJpaRepository;

    public ProblemQueryPersistenceAdapter(
            ChapterJpaRepository chapterJpaRepository,
            ProblemJpaRepository problemJpaRepository
    ) {
        this.chapterJpaRepository = chapterJpaRepository;
        this.problemJpaRepository = problemJpaRepository;
    }

    @Override
    public boolean existsChapter(long chapterId) {
        return chapterJpaRepository.existsById(chapterId);
    }

    @Override
    public List<Long> findProblemIdsByChapter(long chapterId, Long excludedProblemId) {
        return problemJpaRepository.findProblemIdsByChapter(chapterId, excludedProblemId);
    }

    @Override
    public Optional<ProblemSnapshot> findById(long problemId) {
        return problemJpaRepository.findById(problemId).map(this::toSnapshot);
    }

    private ProblemSnapshot toSnapshot(ProblemEntity entity) {
        return new ProblemSnapshot(
                entity.getId(),
                entity.getChapter().getId(),
                entity.getContent(),
                entity.getExplanation(),
                entity.getProblemType(),
                entity.getChoices().stream()
                        .map(choice -> new ProblemChoice(choice.getChoiceNumber(), choice.getContent()))
                        .toList(),
                Set.copyOf(entity.getCorrectChoiceNumbers()),
                Set.copyOf(entity.getAcceptedSubjectiveAnswers())
        );
    }
}
