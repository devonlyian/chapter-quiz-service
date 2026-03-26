package com.quiz.chapterquizservice.submission.application.command;

public record GetSubmissionDetailQuery(
        long userId,
        long problemId
) {
}
