package com.quiz.chapterquizservice.domain.problem.port;

import java.util.Optional;

public interface PresentedProblemRepository {

    Optional<Long> findLastPresentedProblemId(long chapterId, long userId);

    void saveLastPresentedProblem(long chapterId, long userId, long problemId);

}
