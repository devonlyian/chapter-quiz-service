package com.quiz.chapterquizservice.problem.infrastructure.persistence.chapter.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "chapters")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChapterEntity {

    @Id
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    public ChapterEntity(Long id, String title) {
        this.id = id;
        this.title = title;
    }

}
