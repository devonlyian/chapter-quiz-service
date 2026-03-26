package com.quiz.chapterquizservice.infrastructure.persistence.problem.adapter;

import com.quiz.chapterquizservice.domain.problem.model.ProblemChoice;
import com.quiz.chapterquizservice.domain.problem.model.ProblemSnapshot;
import com.quiz.chapterquizservice.domain.problem.port.PresentedProblemRepository;
import com.quiz.chapterquizservice.domain.problem.port.ProblemRepository;
import com.quiz.chapterquizservice.domain.problem.port.ProblemStatisticsRepository;
import com.quiz.chapterquizservice.domain.submission.model.AnswerStatus;
import com.quiz.chapterquizservice.infrastructure.persistence.chapter.repository.ChapterJpaRepository;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.entity.PresentedProblemEntity;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.entity.ProblemEntity;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.entity.ProblemStatisticsEntity;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.repository.PresentedProblemJpaRepository;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.repository.ProblemJpaRepository;
import com.quiz.chapterquizservice.infrastructure.persistence.problem.repository.ProblemStatisticsJpaRepository;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ProblemPersistenceAdapter implements ProblemRepository, ProblemStatisticsRepository,
        PresentedProblemRepository {

    private final ChapterJpaRepository chapterJpaRepository;
    private final ProblemJpaRepository problemJpaRepository;
    private final ProblemStatisticsJpaRepository statisticsJpaRepository;
    private final PresentedProblemJpaRepository presentedProblemJpaRepository;

    public ProblemPersistenceAdapter(
            ChapterJpaRepository chapterJpaRepository,
            ProblemJpaRepository problemJpaRepository,
            ProblemStatisticsJpaRepository statisticsJpaRepository,
            PresentedProblemJpaRepository presentedProblemJpaRepository
    ) {
        this.chapterJpaRepository = chapterJpaRepository;
        this.problemJpaRepository = problemJpaRepository;
        this.statisticsJpaRepository = statisticsJpaRepository;
        this.presentedProblemJpaRepository = presentedProblemJpaRepository;
    }

    @Override
    public boolean existsChapter(long chapterId) {
        return chapterJpaRepository.existsById(chapterId);
    }

    @Override
    public Optional<ProblemSnapshot> findRandomUnsolvedProblem(long chapterId, long userId, Long excludedProblemId) {
        return problemJpaRepository.findRandomUnsolvedProblemId(chapterId, userId, excludedProblemId)
                .flatMap(this::findById);
    }

    @Override
    public Optional<ProblemSnapshot> findById(long problemId) {
        return problemJpaRepository.findById(problemId).map(this::toSnapshot);
    }

    @Override
    public Integer getRoundedCorrectRate(long problemId) {
        return statisticsJpaRepository.findById(problemId)
                .filter(stats -> stats.getSolvedUserCount() >= 30)
                .map(stats -> (int) Math.round((double) stats.getCorrectUserCount() * 100 / stats.getSolvedUserCount()))
                .orElse(null);
    }

    @Override
    public void registerSolvedProblem(long problemId, AnswerStatus answerStatus) {
        ProblemStatisticsEntity statistics = statisticsJpaRepository.findById(problemId)
                .orElseGet(() -> new ProblemStatisticsEntity(problemId));
        statistics.registerSolve(answerStatus == AnswerStatus.CORRECT);
        statisticsJpaRepository.save(statistics);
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
