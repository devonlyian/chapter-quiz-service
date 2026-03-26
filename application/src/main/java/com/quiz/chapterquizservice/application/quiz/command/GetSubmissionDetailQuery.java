package com.quiz.chapterquizservice.application.quiz.command;

public record GetSubmissionDetailQuery(
        long userId,
        long problemId
) {
}
