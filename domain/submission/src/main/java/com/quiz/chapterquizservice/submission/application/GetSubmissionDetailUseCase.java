package com.quiz.chapterquizservice.submission.application;

import com.quiz.chapterquizservice.problem.application.dto.ProblemChoiceView;
import com.quiz.chapterquizservice.problem.domain.exception.ProblemErrorCode;
import com.quiz.chapterquizservice.problem.domain.exception.ProblemException;
import com.quiz.chapterquizservice.problem.domain.model.ProblemSnapshot;
import com.quiz.chapterquizservice.problem.domain.port.ProblemRepository;
import com.quiz.chapterquizservice.statistics.application.GetProblemCorrectRateUseCase;
import com.quiz.chapterquizservice.submission.application.command.GetSubmissionDetailQuery;
import com.quiz.chapterquizservice.submission.application.dto.SubmissionDetailView;
import com.quiz.chapterquizservice.submission.domain.exception.SubmissionErrorCode;
import com.quiz.chapterquizservice.submission.domain.exception.SubmissionException;
import com.quiz.chapterquizservice.submission.domain.model.QuizSubmissionRecord;
import com.quiz.chapterquizservice.submission.domain.port.QuizSubmissionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GetSubmissionDetailUseCase {

    private final QuizSubmissionRepository submissionRepository;
    private final ProblemRepository problemRepository;
    private final GetProblemCorrectRateUseCase getProblemCorrectRateUseCase;

    public GetSubmissionDetailUseCase(
            QuizSubmissionRepository submissionRepository,
            ProblemRepository problemRepository,
            GetProblemCorrectRateUseCase getProblemCorrectRateUseCase
    ) {
        this.submissionRepository = submissionRepository;
        this.problemRepository = problemRepository;
        this.getProblemCorrectRateUseCase = getProblemCorrectRateUseCase;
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
                getProblemCorrectRateUseCase.getCorrectRate(problem.id())
        );
    }

    private List<ProblemChoiceView> toChoiceViews(ProblemSnapshot problem) {
        return problem.choices().stream()
                .map(choice -> new ProblemChoiceView(choice.number(), choice.content()))
                .toList();
    }
}
