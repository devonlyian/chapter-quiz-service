package com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "presented_problems")
@IdClass(PresentedProblemEntity.PresentedProblemId.class)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PresentedProblemEntity {

    @Id
    @Column(name = "chapter_id", nullable = false)
    private Long chapterId;

    @Id
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    public PresentedProblemEntity(Long chapterId, Long userId, Long problemId) {
        this.chapterId = chapterId;
        this.userId = userId;
        this.problemId = problemId;
    }

    public void updateProblemId(Long problemId) {
        this.problemId = problemId;
    }

    @Getter
    @NoArgsConstructor
    @EqualsAndHashCode
    public static class PresentedProblemId implements Serializable {
        private Long chapterId;
        private Long userId;

        public PresentedProblemId(Long chapterId, Long userId) {
            this.chapterId = chapterId;
            this.userId = userId;
        }
    }

}
