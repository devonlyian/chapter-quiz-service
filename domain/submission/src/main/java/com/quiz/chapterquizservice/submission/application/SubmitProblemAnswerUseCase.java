package com.quiz.chapterquizservice.submission.application;

import com.quiz.chapterquizservice.problem.domain.exception.ProblemErrorCode;
import com.quiz.chapterquizservice.problem.domain.exception.ProblemException;
import com.quiz.chapterquizservice.problem.domain.model.ProblemSnapshot;
import com.quiz.chapterquizservice.problem.domain.model.ProblemType;
import com.quiz.chapterquizservice.problem.domain.port.ProblemRepository;
import com.quiz.chapterquizservice.statistics.application.RegisterProblemSolveUseCase;
import com.quiz.chapterquizservice.submission.application.command.SubmitProblemAnswerCommand;
import com.quiz.chapterquizservice.submission.application.dto.SubmissionResultView;
import com.quiz.chapterquizservice.submission.domain.exception.SubmissionErrorCode;
import com.quiz.chapterquizservice.submission.domain.exception.SubmissionException;
import com.quiz.chapterquizservice.submission.domain.model.AnswerEvaluation;
import com.quiz.chapterquizservice.submission.domain.model.AnswerStatus;
import com.quiz.chapterquizservice.submission.domain.model.QuizSubmissionRecord;
import com.quiz.chapterquizservice.submission.domain.model.SubmissionAnswerType;
import com.quiz.chapterquizservice.submission.domain.model.SubmittedAnswer;
import com.quiz.chapterquizservice.submission.domain.port.QuizSubmissionRepository;
import com.quiz.chapterquizservice.submission.domain.service.AnswerEvaluator;
import java.time.Instant;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SubmitProblemAnswerUseCase {

    private final ProblemRepository problemRepository;
    private final QuizSubmissionRepository submissionRepository;
    private final RegisterProblemSolveUseCase registerProblemSolveUseCase;
    private final AnswerEvaluator answerEvaluator;

    public SubmitProblemAnswerUseCase(
            ProblemRepository problemRepository,
            QuizSubmissionRepository submissionRepository,
            RegisterProblemSolveUseCase registerProblemSolveUseCase,
            AnswerEvaluator answerEvaluator
    ) {
        this.problemRepository = problemRepository;
        this.submissionRepository = submissionRepository;
        this.registerProblemSolveUseCase = registerProblemSolveUseCase;
        this.answerEvaluator = answerEvaluator;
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
        registerProblemSolveUseCase.registerSolvedProblem(problem.id(), evaluation.answerStatus() == AnswerStatus.CORRECT);

        return new SubmissionResultView(
                problem.id(),
                problem.problemType(),
                evaluation.answerStatus(),
                problem.explanation(),
                evaluation.correctChoiceNumbers(),
                evaluation.acceptedSubjectiveAnswers()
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
}
