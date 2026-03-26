package com.quiz.chapterquizservice.problem.application.command;

public record GetRandomProblemCommand(
        long chapterId,
        long userId,
        Long skipProblemId
) {
}
