package com.quiz.chapterquizservice.problem.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quiz.chapterquizservice.problem.application.command.GetRandomProblemCommand;
import com.quiz.chapterquizservice.problem.domain.exception.ProblemException;
import com.quiz.chapterquizservice.problem.domain.model.ProblemChoice;
import com.quiz.chapterquizservice.problem.domain.model.ProblemSnapshot;
import com.quiz.chapterquizservice.problem.domain.model.ProblemType;
import com.quiz.chapterquizservice.problem.domain.port.PresentedProblemRepository;
import com.quiz.chapterquizservice.problem.domain.port.ProblemRepository;
import com.quiz.chapterquizservice.problem.domain.port.SolvedProblemReader;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class GetRandomProblemUseCaseTest {

    private final ProblemRepository problemRepository = Mockito.mock(ProblemRepository.class);
    private final PresentedProblemRepository presentedProblemRepository = Mockito.mock(PresentedProblemRepository.class);
    private final SolvedProblemReader solvedProblemReader = Mockito.mock(SolvedProblemReader.class);

    private final GetRandomProblemUseCase useCase = new GetRandomProblemUseCase(
            problemRepository,
            presentedProblemRepository,
            solvedProblemReader
    );

    @Test
    void getRandomProblemExcludesSolvedProblemsThroughPort() {
        GetRandomProblemCommand command = new GetRandomProblemCommand(1L, 100L, null);
        ProblemSnapshot unsolvedProblem = new ProblemSnapshot(
                2L,
                1L,
                "problem",
                "explanation",
                ProblemType.OBJECTIVE,
                List.of(new ProblemChoice(1, "A")),
                Set.of(1),
                Set.of()
        );

        when(problemRepository.existsChapter(1L)).thenReturn(true);
        when(problemRepository.findProblemIdsByChapter(1L, null)).thenReturn(List.of(1L, 2L));
        when(solvedProblemReader.findSolvedProblemIds(1L, 100L)).thenReturn(Set.of(1L));
        when(problemRepository.findById(2L)).thenReturn(Optional.of(unsolvedProblem));

        var result = useCase.getRandomProblem(command);

        assertEquals(2L, result.problemId());
        verify(presentedProblemRepository).saveLastPresentedProblem(1L, 100L, 2L);
    }

    @Test
    void getRandomProblemThrowsWhenEveryCandidateWasSolved() {
        GetRandomProblemCommand command = new GetRandomProblemCommand(1L, 100L, null);

        when(problemRepository.existsChapter(1L)).thenReturn(true);
        when(problemRepository.findProblemIdsByChapter(1L, null)).thenReturn(List.of(1L, 2L));
        when(solvedProblemReader.findSolvedProblemIds(1L, 100L)).thenReturn(Set.of(1L, 2L));

        assertThrows(ProblemException.class, () -> useCase.getRandomProblem(command));
    }
}
