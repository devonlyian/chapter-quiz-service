package com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.repository;

import com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity.ProblemEntity;
import java.util.List;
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
                    order by p.id
                    """,
            nativeQuery = true
    )
    List<Long> findProblemIdsByChapter(
            @Param("chapterId") long chapterId,
            @Param("excludedProblemId") Long excludedProblemId
    );
}
