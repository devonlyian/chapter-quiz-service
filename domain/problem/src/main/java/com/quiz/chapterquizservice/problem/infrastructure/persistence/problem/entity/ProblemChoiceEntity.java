package com.quiz.chapterquizservice.problem.infrastructure.persistence.problem.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "problem_choices")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProblemChoiceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_id", nullable = false)
    private ProblemEntity problem;

    @Column(name = "choice_number", nullable = false)
    private int choiceNumber;

    @Column(nullable = false, length = 255)
    private String content;

    public ProblemChoiceEntity(ProblemEntity problem, int choiceNumber, String content) {
        this.problem = problem;
        this.choiceNumber = choiceNumber;
        this.content = content;
    }

}
