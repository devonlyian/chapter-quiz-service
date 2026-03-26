package com.quiz.chapterquizservice.submission.domain.exception;

import com.quiz.chapterquizservice.common.exception.BusinessException;

public class SubmissionException extends BusinessException {

    public SubmissionException(SubmissionErrorCode errorCode, Object... messageArgs) {
        super(errorCode, messageArgs);
    }

}
