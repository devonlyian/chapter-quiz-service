package com.quiz.chapterquizservice.api.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.quiz.chapterquizservice.domain.problem.exception.ProblemErrorCode;
import com.quiz.chapterquizservice.domain.problem.exception.ProblemException;
import org.junit.jupiter.api.Test;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleBusinessExceptionUsesExceptionStatusAndCode() {
        ProblemException exception = new ProblemException(ProblemErrorCode.PROBLEM_NOT_FOUND, 99L);

        var response = handler.handleBusinessException(exception);

        assertEquals(404, response.getStatusCode().value());
        assertEquals("PROBLEM_NOT_FOUND", response.getBody().code());
        assertEquals("Problem not found. problemId=99", response.getBody().message());
    }

    @Test
    void handleBadRequestUsesInvalidRequestCode() {
        var response = handler.handleBadRequest(new IllegalArgumentException("bad input"));

        assertEquals(400, response.getStatusCode().value());
        assertEquals("INVALID_REQUEST", response.getBody().code());
        assertEquals("bad input", response.getBody().message());
    }

    @Test
    void handleUnexpectedReturnsInternalServerError() {
        var response = handler.handleUnexpected(new RuntimeException("boom"));

        assertEquals(500, response.getStatusCode().value());
        assertEquals("INTERNAL_SERVER_ERROR", response.getBody().code());
        assertEquals("boom", response.getBody().message());
    }

}
