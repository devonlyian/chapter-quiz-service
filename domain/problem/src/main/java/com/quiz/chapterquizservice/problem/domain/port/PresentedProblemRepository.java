package com.quiz.chapterquizservice.problem.domain.port;

import java.util.Optional;

public interface PresentedProblemRepository {

    Optional<Long> findLastPresentedProblemId(long chapterId, long userId);

    void saveLastPresentedProblem(long chapterId, long userId, long problemId);

}
