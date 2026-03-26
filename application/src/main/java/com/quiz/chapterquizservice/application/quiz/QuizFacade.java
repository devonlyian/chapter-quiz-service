package com.quiz.chapterquizservice.application.quiz;

import com.quiz.chapterquizservice.application.quiz.command.GetRandomProblemCommand;
import com.quiz.chapterquizservice.application.quiz.command.GetSubmissionDetailQuery;
import com.quiz.chapterquizservice.application.quiz.command.SubmitProblemAnswerCommand;
import com.quiz.chapterquizservice.application.quiz.dto.ProblemChoiceView;
import com.quiz.chapterquizservice.application.quiz.dto.RandomProblemView;
import com.quiz.chapterquizservice.application.quiz.dto.SubmissionDetailView;
import com.quiz.chapterquizservice.application.quiz.dto.SubmissionResultView;
import com.quiz.chapterquizservice.domain.problem.exception.ProblemErrorCode;
import com.quiz.chapterquizservice.domain.problem.exception.ProblemException;
import com.quiz.chapterquizservice.domain.problem.model.ProblemSnapshot;
import com.quiz.chapterquizservice.domain.problem.model.ProblemType;
import com.quiz.chapterquizservice.domain.problem.port.PresentedProblemRepository;
import com.quiz.chapterquizservice.domain.problem.port.ProblemRepository;
import com.quiz.chapterquizservice.domain.problem.port.ProblemStatisticsRepository;
import com.quiz.chapterquizservice.domain.submission.exception.SubmissionErrorCode;
import com.quiz.chapterquizservice.domain.submission.exception.SubmissionException;
import com.quiz.chapterquizservice.domain.submission.model.AnswerEvaluation;
import com.quiz.chapterquizservice.domain.submission.model.QuizSubmissionRecord;
import com.quiz.chapterquizservice.domain.submission.model.SubmissionAnswerType;
import com.quiz.chapterquizservice.domain.submission.model.SubmittedAnswer;
import com.quiz.chapterquizservice.domain.submission.service.AnswerEvaluator;
import com.quiz.chapterquizservice.domain.submission.port.QuizSubmissionRepository;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class QuizFacade {

    private final ProblemRepository problemRepository;
    private final PresentedProblemRepository presentedProblemRepository;
    private final QuizSubmissionRepository submissionRepository;
    private final ProblemStatisticsRepository problemStatisticsRepository;
    private final AnswerEvaluator answerEvaluator;

    public QuizFacade(
            ProblemRepository problemRepository,
            PresentedProblemRepository presentedProblemRepository,
            QuizSubmissionRepository submissionRepository,
            ProblemStatisticsRepository problemStatisticsRepository,
            AnswerEvaluator answerEvaluator
    ) {
        this.problemRepository = problemRepository;
        this.presentedProblemRepository = presentedProblemRepository;
        this.submissionRepository = submissionRepository;
        this.problemStatisticsRepository = problemStatisticsRepository;
        this.answerEvaluator = answerEvaluator;
    }

    @Transactional
    public RandomProblemView getRandomProblem(GetRandomProblemCommand command) {
        if (!problemRepository.existsChapter(command.chapterId())) {
            throw new ProblemException(ProblemErrorCode.CHAPTER_NOT_FOUND, command.chapterId());
        }

        validateSkipProblem(command);

        ProblemSnapshot problem = problemRepository.findRandomUnsolvedProblem(
                        command.chapterId(),
                        command.userId(),
                        command.skipProblemId()
                )
                .orElseThrow(() -> new ProblemException(
                        ProblemErrorCode.NO_AVAILABLE_PROBLEM,
                        command.chapterId(),
                        command.userId()
                ));

        presentedProblemRepository.saveLastPresentedProblem(command.chapterId(), command.userId(), problem.id());

        return new RandomProblemView(
                problem.chapterId(),
                problem.id(),
                problem.problemType(),
                problem.content(),
                toChoiceViews(problem),
                problemStatisticsRepository.getRoundedCorrectRate(problem.id())
        );
    }

    @Transactional
    public SubmissionResultView submitProblemAnswer(SubmitProblemAnswerCommand command) {
        ProblemSnapshot problem = problemRepository.findById(command.problemId())
                .orElseThrow(() -> new ProblemException(ProblemErrorCode.PROBLEM_NOT_FOUND, command.problemId()));

        if (submissionRepository.existsByUserIdAndProblemId(command.userId(), command.problemId())) {
            throw new SubmissionException(
                    SubmissionErrorCode.DUPLICATE_SUBMISSION,
                    command.problemId(),
                    command.userId()
            );
        }

        SubmittedAnswer submittedAnswer = toSubmittedAnswer(problem.problemType(), command);
        AnswerEvaluation evaluation = answerEvaluator.evaluate(problem, submittedAnswer);

        submissionRepository.save(new QuizSubmissionRecord(
                0L,
                command.userId(),
                problem.chapterId(),
                problem.id(),
                evaluation.answerStatus(),
                command.selectedChoiceNumbers() == null ? Set.of() : Set.copyOf(command.selectedChoiceNumbers()),
                command.subjectiveAnswer(),
                Instant.now()
        ));
        problemStatisticsRepository.registerSolvedProblem(problem.id(), evaluation.answerStatus());

        return new SubmissionResultView(
                problem.id(),
                problem.problemType(),
                evaluation.answerStatus(),
                problem.explanation(),
                evaluation.correctChoiceNumbers(),
                evaluation.acceptedSubjectiveAnswers()
        );
    }

    public SubmissionDetailView getSubmissionDetail(GetSubmissionDetailQuery query) {
        QuizSubmissionRecord submission = submissionRepository.findByUserIdAndProblemId(query.userId(), query.problemId())
                .orElseThrow(() -> new SubmissionException(
                        SubmissionErrorCode.SUBMISSION_HISTORY_NOT_FOUND,
                        query.problemId(),
                        query.userId()
                ));
        ProblemSnapshot problem = problemRepository.findById(query.problemId())
                .orElseThrow(() -> new ProblemException(ProblemErrorCode.PROBLEM_NOT_FOUND, query.problemId()));

        return new SubmissionDetailView(
                problem.id(),
                problem.chapterId(),
                problem.problemType(),
                problem.content(),
                toChoiceViews(problem),
                submission.answerStatus(),
                problem.explanation(),
                problem.correctChoiceNumbers(),
                problem.acceptedSubjectiveAnswers(),
                submission.selectedChoiceNumbers(),
                submission.subjectiveAnswer(),
                problemStatisticsRepository.getRoundedCorrectRate(problem.id())
        );
    }

    private SubmittedAnswer toSubmittedAnswer(ProblemType problemType, SubmitProblemAnswerCommand command) {
        if (problemType == ProblemType.OBJECTIVE && command.answerType() == SubmissionAnswerType.OBJECTIVE) {
            return new SubmittedAnswer.ObjectiveAnswer(command.selectedChoiceNumbers() == null
                    ? Set.of()
                    : Set.copyOf(command.selectedChoiceNumbers()));
        }
        if (problemType == ProblemType.SUBJECTIVE && command.answerType() == SubmissionAnswerType.SUBJECTIVE) {
            return new SubmittedAnswer.SubjectiveAnswer(command.subjectiveAnswer());
        }
        throw new IllegalArgumentException("answerType does not match problemType");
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
