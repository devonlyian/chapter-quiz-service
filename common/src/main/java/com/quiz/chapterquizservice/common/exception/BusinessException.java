package com.quiz.chapterquizservice.common.exception;

import lombok.Getter;

@Getter
public abstract class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    protected BusinessException(ErrorCode errorCode, Object... messageArgs) {
        super(errorCode.message().formatted(messageArgs));
        this.errorCode = errorCode;
    }

    public String getCode() {
        return errorCode.code();
    }

    public int getStatusCode() {
        return errorCode.statusCode();
    }

}
