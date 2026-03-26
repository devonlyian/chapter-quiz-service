package com.quiz.chapterquizservice.statistics.infrastructure.persistence.problem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "problem_statistics")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProblemStatisticsEntity {

    @Id
    @Column(name = "problem_id")
    private Long problemId;

    @Column(name = "solved_user_count", nullable = false)
    private long solvedUserCount;

    @Column(name = "correct_user_count", nullable = false)
    private long correctUserCount;

    public ProblemStatisticsEntity(Long problemId) {
        this.problemId = problemId;
        this.solvedUserCount = 0L;
        this.correctUserCount = 0L;
    }

    public void registerSolve(boolean correct) {
        this.solvedUserCount += 1;
        if (correct) {
            this.correctUserCount += 1;
        }
    }

}
