package com.quiz.chapterquizservice.submission.domain.exception;

import com.quiz.chapterquizservice.common.exception.ErrorCode;

public enum SubmissionErrorCode implements ErrorCode {

    DUPLICATE_SUBMISSION(
            "DUPLICATE_SUBMISSION",
            "Problem already submitted. problemId=%d, userId=%d",
            409
    ),
    SUBMISSION_HISTORY_NOT_FOUND(
            "SUBMISSION_HISTORY_NOT_FOUND",
            "Submission history not found. problemId=%d, userId=%d",
            404
    );

    private final String code;
    private final String message;
    private final int statusCode;

    SubmissionErrorCode(String code, String message, int statusCode) {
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
