package com.quiz.chapterquizservice.domain.submission.model;

import java.time.Instant;
import java.util.Set;

public record QuizSubmissionRecord(
        long id,
        long userId,
        long chapterId,
        long problemId,
        AnswerStatus answerStatus,
        Set<Integer> selectedChoiceNumbers,
        String subjectiveAnswer,
        Instant submittedAt
) {
}
