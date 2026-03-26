package com.quiz.chapterquizservice.domain.problem.exception;

import com.quiz.chapterquizservice.common.exception.ErrorCode;

public enum ProblemErrorCode implements ErrorCode {

    CHAPTER_NOT_FOUND("CHAPTER_NOT_FOUND", "Chapter not found. chapterId=%d", 404),
    INVALID_SKIP_PROBLEM(
            "INVALID_SKIP_PROBLEM",
            "Skip problem must match the last presented problem. chapterId=%d, userId=%d, skipProblemId=%d",
            400
    ),
    NO_AVAILABLE_PROBLEM(
            "NO_AVAILABLE_PROBLEM",
            "No available unsolved problem for chapterId=%d, userId=%d",
            409
    ),
    PROBLEM_NOT_FOUND("PROBLEM_NOT_FOUND", "Problem not found. problemId=%d", 404);

    private final String code;
    private final String message;
    private final int statusCode;

    ProblemErrorCode(String code, String message, int statusCode) {
        this.code = code;
        this.message = message;
        this.statusCode = statusCode;
    }

    @Override
    public String code() {
        return code;
    }

    @Override
    public String message() {
        return message;
    }

    @Override
    public int statusCode() {
        return statusCode;
    }

}
