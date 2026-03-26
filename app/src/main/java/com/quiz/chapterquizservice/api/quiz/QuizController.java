package com.quiz.chapterquizservice.api.quiz;

import com.quiz.chapterquizservice.api.quiz.request.RandomProblemRequest;
import com.quiz.chapterquizservice.api.quiz.request.SubmitProblemAnswerRequest;
import com.quiz.chapterquizservice.api.quiz.response.ProblemChoiceResponse;
import com.quiz.chapterquizservice.api.quiz.response.RandomProblemResponse;
import com.quiz.chapterquizservice.api.quiz.response.SubmissionDetailResponse;
import com.quiz.chapterquizservice.api.quiz.response.SubmissionResultResponse;
import com.quiz.chapterquizservice.problem.application.GetRandomProblemUseCase;
import com.quiz.chapterquizservice.problem.application.command.GetRandomProblemCommand;
import com.quiz.chapterquizservice.problem.application.dto.ProblemChoiceView;
import com.quiz.chapterquizservice.problem.application.dto.RandomProblemView;
import com.quiz.chapterquizservice.statistics.application.GetProblemCorrectRateUseCase;
import com.quiz.chapterquizservice.submission.application.GetSubmissionDetailUseCase;
import com.quiz.chapterquizservice.submission.application.SubmitProblemAnswerUseCase;
import com.quiz.chapterquizservice.submission.application.command.GetSubmissionDetailQuery;
import com.quiz.chapterquizservice.submission.application.command.SubmitProblemAnswerCommand;
import com.quiz.chapterquizservice.submission.application.dto.SubmissionDetailView;
import com.quiz.chapterquizservice.submission.application.dto.SubmissionResultView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Quiz", description = "단원별 문제 풀이 API")
public class QuizController {

    private final GetRandomProblemUseCase getRandomProblemUseCase;
    private final SubmitProblemAnswerUseCase submitProblemAnswerUseCase;
    private final GetSubmissionDetailUseCase getSubmissionDetailUseCase;
    private final GetProblemCorrectRateUseCase getProblemCorrectRateUseCase;

    public QuizController(
            GetRandomProblemUseCase getRandomProblemUseCase,
            SubmitProblemAnswerUseCase submitProblemAnswerUseCase,
            GetSubmissionDetailUseCase getSubmissionDetailUseCase,
            GetProblemCorrectRateUseCase getProblemCorrectRateUseCase
    ) {
        this.getRandomProblemUseCase = getRandomProblemUseCase;
        this.submitProblemAnswerUseCase = submitProblemAnswerUseCase;
        this.getSubmissionDetailUseCase = getSubmissionDetailUseCase;
        this.getProblemCorrectRateUseCase = getProblemCorrectRateUseCase;
    }

    @PostMapping("/chapters/{chapterId}/problems/random")
    @Operation(summary = "미풀이 랜덤 문제 조회", description = "skipProblemId를 보내면 직전에 건너뛴 문제를 제외하고 다음 문제를 조회합니다.")
    public RandomProblemResponse getRandomProblem(
            @PathVariable long chapterId,
            @Valid @RequestBody RandomProblemRequest request
    ) {
        validatePositiveId(chapterId, "chapterId");
        RandomProblemView view = getRandomProblemUseCase.getRandomProblem(new GetRandomProblemCommand(
                chapterId,
                request.userId(),
                request.skipProblemId()
        ));
        Integer answerCorrectRate = getProblemCorrectRateUseCase.getCorrectRate(view.problemId());
        return new RandomProblemResponse(
                view.chapterId(),
                view.problemId(),
                view.problemType(),
                view.content(),
                toChoiceResponses(view.choices()),
                answerCorrectRate
        );
    }

    @PostMapping("/problems/{problemId}/submissions")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "문제 제출", description = "객관식/주관식 답안을 제출하고 즉시 채점 결과와 해설을 반환합니다.")
    public SubmissionResultResponse submitProblem(
            @PathVariable long problemId,
            @Valid @RequestBody SubmitProblemAnswerRequest request
    ) {
        validatePositiveId(problemId, "problemId");
        validateSubmitRequest(request);
        SubmissionResultView view = submitProblemAnswerUseCase.submitProblemAnswer(new SubmitProblemAnswerCommand(
                problemId,
                request.userId(),
                request.answerType(),
                request.selectedChoiceNumbers(),
                request.subjectiveAnswer()
        ));
        return new SubmissionResultResponse(
                view.problemId(),
                view.problemType(),
                view.answerStatus(),
                view.explanation(),
                view.correctChoiceNumbers(),
                view.acceptedSubjectiveAnswers()
        );
    }

    @GetMapping("/users/{userId}/problems/{problemId}/submission")
    @Operation(summary = "풀이 이력 상세 조회")
    public SubmissionDetailResponse getSubmissionDetail(
            @PathVariable long userId,
            @PathVariable long problemId
    ) {
        validatePositiveId(userId, "userId");
        validatePositiveId(problemId, "problemId");
        SubmissionDetailView view = getSubmissionDetailUseCase.getSubmissionDetail(new GetSubmissionDetailQuery(userId, problemId));
        return new SubmissionDetailResponse(
                view.problemId(),
                view.chapterId(),
                view.problemType(),
                view.content(),
                toChoiceResponses(view.choices()),
                view.answerStatus(),
                view.explanation(),
                view.correctChoiceNumbers(),
                view.acceptedSubjectiveAnswers(),
                view.selectedChoiceNumbers(),
                view.subjectiveAnswer(),
                view.answerCorrectRate()
        );
    }

    private void validateSubmitRequest(SubmitProblemAnswerRequest request) {
        if (request.answerType() == null) {
            throw new IllegalArgumentException("answerType is required");
        }
        switch (request.answerType()) {
            case OBJECTIVE -> {
                if (!request.hasObjectiveAnswer()) {
                    throw new IllegalArgumentException("selectedChoiceNumbers is required for objective answers");
                }
                if (!request.hasValidObjectiveChoiceNumbers()) {
                    throw new IllegalArgumentException("selectedChoiceNumbers must be unique values between 1 and 5");
                }
            }
            case SUBJECTIVE -> {
                if (!request.hasSubjectiveAnswer()) {
                    throw new IllegalArgumentException("subjectiveAnswer is required for subjective answers");
                }
            }
        }
    }

    private void validatePositiveId(long value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
    }

    private List<ProblemChoiceResponse> toChoiceResponses(List<ProblemChoiceView> choices) {
        return choices.stream()
                .map(choice -> new ProblemChoiceResponse(choice.number(), choice.content()))
                .toList();
    }

}
