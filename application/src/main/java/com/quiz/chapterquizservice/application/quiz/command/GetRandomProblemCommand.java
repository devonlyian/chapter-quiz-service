package com.quiz.chapterquizservice.application.quiz.command;

public record GetRandomProblemCommand(
        long chapterId,
        long userId,
        Long skipProblemId
) {
}
