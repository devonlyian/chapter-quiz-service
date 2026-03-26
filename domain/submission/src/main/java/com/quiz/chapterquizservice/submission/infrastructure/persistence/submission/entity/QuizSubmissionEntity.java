package com.quiz.chapterquizservice.submission.infrastructure.persistence.submission.entity;

import com.quiz.chapterquizservice.submission.domain.model.AnswerStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(
        name = "quiz_submissions",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_submission_user_problem", columnNames = {"user_id", "problem_id"})
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuizSubmissionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private long userId;

    @Column(name = "chapter_id", nullable = false)
    private long chapterId;

    @Column(name = "problem_id", nullable = false)
    private long problemId;

    @Enumerated(EnumType.STRING)
    @Column(name = "answer_status", nullable = false, length = 20)
    private AnswerStatus answerStatus;

    @ElementCollection
    @CollectionTable(name = "quiz_submission_choices", joinColumns = @JoinColumn(name = "submission_id"))
    @Column(name = "choice_number", nullable = false)
    @OrderBy("asc")
    private Set<Integer> selectedChoiceNumbers = new LinkedHashSet<>();

    @Column(name = "subjective_answer", length = 1000)
    private String subjectiveAnswer;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt;

    public QuizSubmissionEntity(
            long userId,
            long chapterId,
            long problemId,
            AnswerStatus answerStatus,
            Set<Integer> selectedChoiceNumbers,
            String subjectiveAnswer,
            Instant submittedAt
    ) {
        this.userId = userId;
        this.chapterId = chapterId;
        this.problemId = problemId;
        this.answerStatus = answerStatus;
        this.selectedChoiceNumbers = new LinkedHashSet<>(selectedChoiceNumbers);
        this.subjectiveAnswer = subjectiveAnswer;
        this.submittedAt = submittedAt;
    }

}
