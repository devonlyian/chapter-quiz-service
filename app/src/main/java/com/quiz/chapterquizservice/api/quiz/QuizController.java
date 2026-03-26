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
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

    private static final String RANDOM_PROBLEM_REQUEST_EXAMPLE = """
            {
              "userId": 1001,
              "skipProblemId": 1
            }
            """;

    private static final String RANDOM_PROBLEM_RESPONSE_EXAMPLE = """
            {
              "chapterId": 1,
              "problemId": 2,
              "problemType": "OBJECTIVE",
              "content": "다음 중 자바의 접근 제어자가 아닌 것은 무엇인가요?",
              "choices": [
                {"number": 1, "content": "public"},
                {"number": 2, "content": "private"},
                {"number": 3, "content": "protected"},
                {"number": 4, "content": "friend"},
                {"number": 5, "content": "default"}
              ],
              "answerCorrectRate": null
            }
            """;

    private static final String OBJECTIVE_SUBMISSION_REQUEST_EXAMPLE = """
            {
              "userId": 1001,
              "answerType": "OBJECTIVE",
              "selectedChoiceNumbers": [1, 2, 4]
            }
            """;

    private static final String SUBJECTIVE_SUBMISSION_REQUEST_EXAMPLE = """
            {
              "userId": 1001,
              "answerType": "SUBJECTIVE",
              "subjectiveAnswer": "Tomcat"
            }
            """;

    private static final String SUBMISSION_RESULT_RESPONSE_EXAMPLE = """
            {
              "problemId": 4,
              "problemType": "OBJECTIVE",
              "answerStatus": "CORRECT",
              "explanation": "결합도 감소와 테스트 용이성 향상이 핵심입니다.",
              "correctChoiceNumbers": [1, 2, 4],
              "acceptedSubjectiveAnswers": []
            }
            """;

    private static final String SUBMISSION_DETAIL_RESPONSE_EXAMPLE = """
            {
              "problemId": 4,
              "chapterId": 2,
              "problemType": "OBJECTIVE",
              "content": "Spring의 DI 장점을 모두 고르세요.",
              "choices": [
                {"number": 1, "content": "객체 간 결합도를 낮춘다"},
                {"number": 2, "content": "테스트 대역 주입이 쉬워진다"},
                {"number": 3, "content": "컴파일 시간을 항상 절반으로 줄인다"},
                {"number": 4, "content": "구현 교체를 쉽게 한다"},
                {"number": 5, "content": "DB 연결을 자동으로 두 배 빠르게 만든다"}
              ],
              "answerStatus": "CORRECT",
              "explanation": "결합도 감소와 테스트 용이성 향상이 핵심입니다.",
              "correctChoiceNumbers": [1, 2, 4],
              "acceptedSubjectiveAnswers": [],
              "selectedChoiceNumbers": [1, 2, 4],
              "subjectiveAnswer": null,
              "answerCorrectRate": null
            }
            """;

    private static final String ERROR_RESPONSE_EXAMPLE = """
            {
              "code": "INVALID_REQUEST",
              "message": "selectedChoiceNumbers is required for objective answers",
              "timestamp": "2026-03-26T06:00:00Z"
            }
            """;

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
    @Operation(
            summary = "미풀이 랜덤 문제 조회",
            description = "skipProblemId를 보내면 직전에 건너뛴 문제를 제외하고 다음 문제를 조회합니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RandomProblemRequest.class),
                            examples = @ExampleObject(
                                    name = "chapter-1-random-request",
                                    summary = "1번 단원의 다음 문제 조회",
                                    value = RANDOM_PROBLEM_REQUEST_EXAMPLE
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "미풀이 문제 조회 성공",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = RandomProblemResponse.class),
                            examples = @ExampleObject(
                                    name = "chapter-1-random-response",
                                    summary = "1번 단원의 실제 seed 데이터 응답",
                                    value = RANDOM_PROBLEM_RESPONSE_EXAMPLE
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.quiz.chapterquizservice.api.common.ErrorResponse.class),
                            examples = @ExampleObject(value = ERROR_RESPONSE_EXAMPLE)
                    )
            )
    })
    public RandomProblemResponse getRandomProblem(
            @Parameter(description = "조회할 단원 ID", example = "1")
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
    @Operation(
            summary = "문제 제출",
            description = "객관식/주관식 답안을 제출하고 즉시 채점 결과와 해설을 반환합니다. 같은 userId는 같은 problemId에 중복 제출할 수 없으므로 반복 테스트 시 userId를 변경하세요.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SubmitProblemAnswerRequest.class),
                            examples = {
                                    @ExampleObject(
                                            name = "objective-correct-answer",
                                            summary = "4번 문제 객관식 정답 제출",
                                            value = OBJECTIVE_SUBMISSION_REQUEST_EXAMPLE
                                    ),
                                    @ExampleObject(
                                            name = "subjective-correct-answer",
                                            summary = "3번 문제 주관식 정답 제출",
                                            value = SUBJECTIVE_SUBMISSION_REQUEST_EXAMPLE
                                    )
                            }
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "제출 성공",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SubmissionResultResponse.class),
                            examples = @ExampleObject(
                                    name = "submission-result-response",
                                    summary = "4번 문제 정답 제출 결과",
                                    value = SUBMISSION_RESULT_RESPONSE_EXAMPLE
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.quiz.chapterquizservice.api.common.ErrorResponse.class),
                            examples = @ExampleObject(value = ERROR_RESPONSE_EXAMPLE)
                    )
            )
    })
    public SubmissionResultResponse submitProblem(
            @Parameter(description = "제출할 문제 ID", example = "4")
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
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "풀이 이력 조회 성공",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SubmissionDetailResponse.class),
                            examples = @ExampleObject(
                                    name = "submission-detail-response",
                                    summary = "사용자 1001의 4번 문제 제출 상세",
                                    value = SUBMISSION_DETAIL_RESPONSE_EXAMPLE
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "풀이 이력을 찾을 수 없음",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = com.quiz.chapterquizservice.api.common.ErrorResponse.class),
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "code": "SUBMISSION_HISTORY_NOT_FOUND",
                                              "message": "Submission history not found",
                                              "timestamp": "2026-03-26T06:00:00Z"
                                            }
                                            """
                            )
                    )
            )
    })
    public SubmissionDetailResponse getSubmissionDetail(
            @Parameter(description = "조회할 사용자 ID", example = "1001")
            @PathVariable long userId,
            @Parameter(description = "조회할 문제 ID", example = "4")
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
