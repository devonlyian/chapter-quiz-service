package com.quiz.chapterquizservice.problem.infrastructure.persistence.chapter.repository;

import com.quiz.chapterquizservice.problem.infrastructure.persistence.chapter.entity.ChapterEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChapterJpaRepository extends JpaRepository<ChapterEntity, Long> {
}
