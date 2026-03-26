package com.quiz.chapterquizservice.domain.problem.exception;

import com.quiz.chapterquizservice.common.exception.BusinessException;

public class ProblemException extends BusinessException {

    public ProblemException(ProblemErrorCode errorCode, Object... messageArgs) {
        super(errorCode, messageArgs);
    }

}
