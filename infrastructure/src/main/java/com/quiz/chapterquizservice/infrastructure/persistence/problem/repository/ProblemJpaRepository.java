package com.quiz.chapterquizservice.infrastructure.persistence.problem.repository;

import com.quiz.chapterquizservice.infrastructure.persistence.problem.entity.ProblemEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProblemJpaRepository extends JpaRepository<ProblemEntity, Long> {

    @Query(
            value = """
                    select p.id
                    from problems p
                    where p.chapter_id = :chapterId
                      and (:excludedProblemId is null or p.id <> :excludedProblemId)
                      and not exists (
                          select 1
                          from quiz_submissions qs
                          where qs.user_id = :userId
                            and qs.problem_id = p.id
                      )
                    order by rand()
                    limit 1
                    """,
            nativeQuery = true
    )
    Optional<Long> findRandomUnsolvedProblemId(
            @Param("chapterId") long chapterId,
            @Param("userId") long userId,
            @Param("excludedProblemId") Long excludedProblemId
    );
}
