package com.quiz.chapterquizservice.api.quiz;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.quiz.chapterquizservice.api.common.GlobalExceptionHandler;
import com.quiz.chapterquizservice.application.quiz.QuizFacade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class QuizControllerTest {

    private final QuizFacade quizFacade = Mockito.mock(QuizFacade.class);

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new QuizController(quizFacade))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getRandomProblemRejectsNegativeChapterId() throws Exception {
        mockMvc.perform(post("/api/v1/chapters/-1/problems/random")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("chapterId must be positive"));

        verifyNoInteractions(quizFacade);
    }

    @Test
    void submitProblemRejectsObjectiveRequestWithoutChoices() throws Exception {
        mockMvc.perform(post("/api/v1/problems/1/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 1,
                                  "answerType": "OBJECTIVE"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("selectedChoiceNumbers is required for objective answers"));

        verifyNoInteractions(quizFacade);
    }

    @Test
    void submitProblemRejectsSubjectiveRequestWithoutAnswerText() throws Exception {
        mockMvc.perform(post("/api/v1/problems/3/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": 1,
                                  "answerType": "SUBJECTIVE"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"))
                .andExpect(jsonPath("$.message").value("subjectiveAnswer is required for subjective answers"));

        verifyNoInteractions(quizFacade);
    }

}
