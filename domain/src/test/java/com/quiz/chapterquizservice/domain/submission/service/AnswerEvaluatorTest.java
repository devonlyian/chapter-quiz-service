package com.quiz.chapterquizservice.domain.submission.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.quiz.chapterquizservice.domain.problem.model.ProblemChoice;
import com.quiz.chapterquizservice.domain.problem.model.ProblemSnapshot;
import com.quiz.chapterquizservice.domain.problem.model.ProblemType;
import com.quiz.chapterquizservice.domain.submission.model.AnswerEvaluation;
import com.quiz.chapterquizservice.domain.submission.model.AnswerStatus;
import com.quiz.chapterquizservice.domain.submission.model.SubmittedAnswer;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class AnswerEvaluatorTest {

    private final AnswerEvaluator answerEvaluator = new AnswerEvaluator();

    @Test
    void objectiveAnswerReturnsPartialWhenAtLeastOneCorrectChoiceIsIncluded() {
        ProblemSnapshot problem = new ProblemSnapshot(
                1L,
                1L,
                "content",
                "explanation",
                ProblemType.OBJECTIVE,
                List.of(new ProblemChoice(1, "A"), new ProblemChoice(2, "B"), new ProblemChoice(3, "C")),
                Set.of(1, 2),
                Set.of()
        );

        AnswerEvaluation result = answerEvaluator.evaluate(problem, new SubmittedAnswer.ObjectiveAnswer(Set.of(1, 3)));

        assertEquals(AnswerStatus.PARTIAL, result.answerStatus());
        assertEquals(Set.of(1, 2), result.correctChoiceNumbers());
    }

    @Test
    void objectiveAnswerReturnsCorrectWhenChoicesExactlyMatch() {
        ProblemSnapshot problem = new ProblemSnapshot(
                1L,
                1L,
                "content",
                "explanation",
                ProblemType.OBJECTIVE,
                List.of(new ProblemChoice(1, "A"), new ProblemChoice(2, "B")),
                Set.of(1, 2),
                Set.of()
        );

        AnswerEvaluation result = answerEvaluator.evaluate(problem, new SubmittedAnswer.ObjectiveAnswer(Set.of(1, 2)));

        assertEquals(AnswerStatus.CORRECT, result.answerStatus());
    }

    @Test
    void objectiveAnswerReturnsIncorrectWhenNoCorrectChoiceIsIncluded() {
        ProblemSnapshot problem = new ProblemSnapshot(
                1L,
                1L,
                "content",
                "explanation",
                ProblemType.OBJECTIVE,
                List.of(new ProblemChoice(1, "A"), new ProblemChoice(2, "B"), new ProblemChoice(3, "C")),
                Set.of(1, 2),
                Set.of()
        );

        AnswerEvaluation result = answerEvaluator.evaluate(problem, new SubmittedAnswer.ObjectiveAnswer(Set.of(3)));

        assertEquals(AnswerStatus.INCORRECT, result.answerStatus());
    }

    @Test
    void subjectiveAnswerIsCaseInsensitiveAfterNormalization() {
        ProblemSnapshot problem = new ProblemSnapshot(
                2L,
                2L,
                "content",
                "explanation",
                ProblemType.SUBJECTIVE,
                List.of(),
                Set.of(),
                Set.of("Apache Tomcat")
        );

        AnswerEvaluation result = answerEvaluator.evaluate(problem, new SubmittedAnswer.SubjectiveAnswer(" apache   tomcat "));

        assertEquals(AnswerStatus.CORRECT, result.answerStatus());
        assertTrue(result.acceptedSubjectiveAnswers().contains("apache tomcat"));
    }

    @Test
    void subjectiveAnswerReturnsIncorrectWhenAnswerDoesNotMatch() {
        ProblemSnapshot problem = new ProblemSnapshot(
                2L,
                2L,
                "content",
                "explanation",
                ProblemType.SUBJECTIVE,
                List.of(),
                Set.of(),
                Set.of("Apache Tomcat")
        );

        AnswerEvaluation result = answerEvaluator.evaluate(problem, new SubmittedAnswer.SubjectiveAnswer("Netty"));

        assertEquals(AnswerStatus.INCORRECT, result.answerStatus());
    }

    @Test
    void throwsWhenProblemTypeAndAnswerTypeDoNotMatch() {
        ProblemSnapshot problem = new ProblemSnapshot(
                3L,
                3L,
                "content",
                "explanation",
                ProblemType.OBJECTIVE,
                List.of(new ProblemChoice(1, "A")),
                Set.of(1),
                Set.of()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> answerEvaluator.evaluate(problem, new SubmittedAnswer.SubjectiveAnswer("A"))
        );
    }

}
