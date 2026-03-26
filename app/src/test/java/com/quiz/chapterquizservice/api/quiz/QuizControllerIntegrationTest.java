package com.quiz.chapterquizservice.api.quiz;

import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class QuizControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void randomProblemReturnsUnsolvedProblemForChapter() throws Exception {
        mockMvc.perform(post("/api/v1/chapters/1/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 1001
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chapterId").value(1))
                .andExpect(jsonPath("$.problemId").isNumber())
                .andExpect(jsonPath("$.content").isString())
                .andExpect(jsonPath("$.choices").isArray());
    }

    @Test
    void submitAndReadHistoryFlowWorks() throws Exception {
        mockMvc.perform(post("/api/v1/problems/4/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 2001,
                                  "answerType": "OBJECTIVE",
                                  "selectedChoiceNumbers": [1, 3]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.problemId").value(4))
                .andExpect(jsonPath("$.answerStatus").value("PARTIAL"))
                .andExpect(jsonPath("$.correctChoiceNumbers").isArray());

        mockMvc.perform(get("/api/v1/users/2001/problems/4/submission"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problemId").value(4))
                .andExpect(jsonPath("$.answerStatus").value("PARTIAL"))
                .andExpect(jsonPath("$.selectedChoiceNumbers").isArray())
                .andExpect(jsonPath("$.answerCorrectRate").value(nullValue()));
    }

    @Test
    void duplicateSubmissionReturnsConflict() throws Exception {
        String requestBody = """
                {
                  "userId": 3001,
                  "answerType": "SUBJECTIVE",
                  "subjectiveAnswer": "Tomcat"
                }
                """;

        mockMvc.perform(post("/api/v1/problems/3/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/problems/3/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_SUBMISSION"));
    }

    @Test
    void returnsBadRequestWhenSkipProblemDoesNotMatchCurrentPresentedProblem() throws Exception {
        mockMvc.perform(post("/api/v1/chapters/1/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 3501,
                                  "skipProblemId": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_SKIP_PROBLEM"));
    }

    @Test
    void skipOnlyExcludesTheProblemBeingSkippedOnThatRequest() throws Exception {
        MvcResult firstResponse = mockMvc.perform(post("/api/v1/chapters/1/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 4001
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();

        int firstProblemId = JsonPath.read(firstResponse.getResponse().getContentAsString(), "$.problemId");

        MvcResult skippedResponse = mockMvc.perform(post("/api/v1/chapters/1/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 4001,
                                  "skipProblemId": %d
                                }
                                """.formatted(firstProblemId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problemId").value(not(firstProblemId)))
                .andReturn();

        int secondProblemId = JsonPath.read(skippedResponse.getResponse().getContentAsString(), "$.problemId");

        mockMvc.perform(post("/api/v1/chapters/1/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 4001,
                                  "skipProblemId": %d
                                }
                                """.formatted(firstProblemId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_SKIP_PROBLEM"));

        mockMvc.perform(post("/api/v1/chapters/1/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 4001,
                                  "skipProblemId": %d
                                }
                                """.formatted(secondProblemId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.problemId").value(firstProblemId));
    }

    @Test
    void returnsConflictWhenUserSolvedAllProblemsInChapter() throws Exception {
        mockMvc.perform(post("/api/v1/problems/1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 4101,
                                  "answerType": "OBJECTIVE",
                                  "selectedChoiceNumbers": [4]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/problems/2/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 4101,
                                  "answerType": "OBJECTIVE",
                                  "selectedChoiceNumbers": [4]
                                }
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/chapters/1/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 4101
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("NO_AVAILABLE_PROBLEM"));
    }

    @Test
    void chapterNotFoundReturnsNotFound() throws Exception {
        mockMvc.perform(post("/api/v1/chapters/999/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 4151
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("CHAPTER_NOT_FOUND"));
    }

    @Test
    void correctRateIsRoundedOnlyAfterThirtySolvedUsers() throws Exception {
        for (int userId = 4201; userId <= 4230; userId++) {
            boolean correct = userId <= 4220;
            mockMvc.perform(post("/api/v1/problems/1/submissions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "userId": %d,
                                      "answerType": "OBJECTIVE",
                                      "selectedChoiceNumbers": %s
                                    }
                                    """.formatted(userId, correct ? "[4]" : "[1]")))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/v1/users/4201/problems/1/submission"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answerCorrectRate").value(67));
    }

    @Test
    void correctRateRemainsNullBeforeThirtySolvedUsers() throws Exception {
        for (int userId = 5001; userId <= 5029; userId++) {
            mockMvc.perform(post("/api/v1/problems/1/submissions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "userId": %d,
                                      "answerType": "OBJECTIVE",
                                      "selectedChoiceNumbers": [4]
                                    }
                                    """.formatted(userId)))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/v1/users/5001/problems/1/submission"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answerCorrectRate").value(nullValue()));
    }

    @Test
    void partialAnswersAreCountedAsIncorrectInCorrectRate() throws Exception {
        for (int userId = 5101; userId <= 5130; userId++) {
            boolean correct = userId <= 5115;
            mockMvc.perform(post("/api/v1/problems/4/submissions")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "userId": %d,
                                      "answerType": "OBJECTIVE",
                                      "selectedChoiceNumbers": %s
                                    }
                                    """.formatted(userId, correct ? "[1,2,4]" : "[1,2]")))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(get("/api/v1/users/5101/problems/4/submission"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answerCorrectRate").value(50));
    }

    @Test
    void objectiveAnswerMustUseChoiceNumbersWithinOneToFive() throws Exception {
        mockMvc.perform(post("/api/v1/problems/1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 4301,
                                  "answerType": "OBJECTIVE",
                                  "selectedChoiceNumbers": [6]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    void rejectsMismatchedAnswerTypeForProblemType() throws Exception {
        mockMvc.perform(post("/api/v1/problems/1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 4302,
                                  "answerType": "SUBJECTIVE",
                                  "subjectiveAnswer": "String"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("answerType does not match problemType"));
    }

    @Test
    void subjectiveAnswerMustRespectMaximumLength() throws Exception {
        mockMvc.perform(post("/api/v1/problems/3/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 4304,
                                  "answerType": "SUBJECTIVE",
                                  "subjectiveAnswer": "%s"
                                }
                                """.formatted("x".repeat(1001))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("subjectiveAnswer must be at most 1000 characters"));
    }

    @Test
    void problemNotFoundReturnsNotFoundWhenSubmitting() throws Exception {
        mockMvc.perform(post("/api/v1/problems/999/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 4303,
                                  "answerType": "OBJECTIVE",
                                  "selectedChoiceNumbers": [1]
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PROBLEM_NOT_FOUND"));
    }

    @Test
    void submissionHistoryNotFoundReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/users/9999/problems/1/submission"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("SUBMISSION_HISTORY_NOT_FOUND"));
    }

}
