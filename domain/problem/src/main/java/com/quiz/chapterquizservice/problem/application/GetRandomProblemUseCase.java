package com.quiz.chapterquizservice.problem.application;

import com.quiz.chapterquizservice.problem.application.command.GetRandomProblemCommand;
import com.quiz.chapterquizservice.problem.application.dto.ProblemChoiceView;
import com.quiz.chapterquizservice.problem.application.dto.RandomProblemView;
import com.quiz.chapterquizservice.problem.domain.exception.ProblemErrorCode;
import com.quiz.chapterquizservice.problem.domain.exception.ProblemException;
import com.quiz.chapterquizservice.problem.domain.model.ProblemSnapshot;
import com.quiz.chapterquizservice.problem.domain.port.PresentedProblemRepository;
import com.quiz.chapterquizservice.problem.domain.port.ProblemRepository;
import com.quiz.chapterquizservice.problem.domain.port.UnsolvedProblemReader;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GetRandomProblemUseCase {

    private final ProblemRepository problemRepository;
    private final PresentedProblemRepository presentedProblemRepository;
    private final UnsolvedProblemReader unsolvedProblemReader;

    public GetRandomProblemUseCase(
            ProblemRepository problemRepository,
            PresentedProblemRepository presentedProblemRepository,
            UnsolvedProblemReader unsolvedProblemReader
    ) {
        this.problemRepository = problemRepository;
        this.presentedProblemRepository = presentedProblemRepository;
        this.unsolvedProblemReader = unsolvedProblemReader;
    }

    @Transactional
    public RandomProblemView getRandomProblem(GetRandomProblemCommand command) {
        if (!problemRepository.existsChapter(command.chapterId())) {
            throw new ProblemException(ProblemErrorCode.CHAPTER_NOT_FOUND, command.chapterId());
        }

        validateSkipProblem(command);
        long candidateCount = unsolvedProblemReader.countUnsolvedProblems(
                command.chapterId(),
                command.userId(),
                command.skipProblemId()
        );

        if (candidateCount == 0) {
            throw new ProblemException(
                    ProblemErrorCode.NO_AVAILABLE_PROBLEM,
                    command.chapterId(),
                    command.userId()
            );
        }

        long selectedProblemId = unsolvedProblemReader.findUnsolvedProblemId(
                        command.chapterId(),
                        command.userId(),
                        command.skipProblemId(),
                        ThreadLocalRandom.current().nextLong(candidateCount)
                )
                .orElseThrow(() -> new ProblemException(
                        ProblemErrorCode.NO_AVAILABLE_PROBLEM,
                        command.chapterId(),
                        command.userId()
                ));
        ProblemSnapshot problem = problemRepository.findById(selectedProblemId)
                .orElseThrow(() -> new ProblemException(
                        ProblemErrorCode.PROBLEM_NOT_FOUND,
                        selectedProblemId
                ));
        presentedProblemRepository.saveLastPresentedProblem(command.chapterId(), command.userId(), problem.id());

        return new RandomProblemView(
                problem.chapterId(),
                problem.id(),
                problem.problemType(),
                problem.content(),
                toChoiceViews(problem)
        );
    }

    private void validateSkipProblem(GetRandomProblemCommand command) {
        if (command.skipProblemId() == null) {
            return;
        }

        long lastPresentedProblemId = presentedProblemRepository.findLastPresentedProblemId(command.chapterId(), command.userId())
                .orElseThrow(() -> new ProblemException(
                        ProblemErrorCode.INVALID_SKIP_PROBLEM,
                        command.chapterId(),
                        command.userId(),
                        command.skipProblemId()
                ));

        if (lastPresentedProblemId != command.skipProblemId()) {
            throw new ProblemException(
                    ProblemErrorCode.INVALID_SKIP_PROBLEM,
                    command.chapterId(),
                    command.userId(),
                    command.skipProblemId()
            );
        }
    }

    private List<ProblemChoiceView> toChoiceViews(ProblemSnapshot problem) {
        return problem.choices().stream()
                .map(choice -> new ProblemChoiceView(choice.number(), choice.content()))
                .toList();
    }
}
