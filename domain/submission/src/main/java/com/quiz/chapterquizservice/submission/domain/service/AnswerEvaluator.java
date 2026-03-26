package com.quiz.chapterquizservice.submission.domain.service;

import com.quiz.chapterquizservice.problem.domain.model.ProblemSnapshot;
import com.quiz.chapterquizservice.problem.domain.model.ProblemType;
import com.quiz.chapterquizservice.submission.domain.model.AnswerEvaluation;
import com.quiz.chapterquizservice.submission.domain.model.AnswerStatus;
import com.quiz.chapterquizservice.submission.domain.model.SubmittedAnswer;
import java.util.Locale;
import java.util.Set;

public class AnswerEvaluator {

    public AnswerEvaluation evaluate(ProblemSnapshot problem, SubmittedAnswer answer) {
        if (problem.problemType() == ProblemType.OBJECTIVE && answer instanceof SubmittedAnswer.ObjectiveAnswer objectiveAnswer) {
            return evaluateObjective(problem, objectiveAnswer);
        }
        if (problem.problemType() == ProblemType.SUBJECTIVE && answer instanceof SubmittedAnswer.SubjectiveAnswer subjectiveAnswer) {
            return evaluateSubjective(problem, subjectiveAnswer);
        }
        throw new IllegalArgumentException("Problem type and submitted answer type do not match");
    }

    private AnswerEvaluation evaluateObjective(ProblemSnapshot problem, SubmittedAnswer.ObjectiveAnswer answer) {
        Set<Integer> submitted = answer.choiceNumbers();
        Set<Integer> correct = problem.correctChoiceNumbers();

        AnswerStatus status;
        if (submitted.equals(correct)) {
            status = AnswerStatus.CORRECT;
        } else if (!intersection(submitted, correct).isEmpty()) {
            status = AnswerStatus.PARTIAL;
        } else {
            status = AnswerStatus.INCORRECT;
        }

        return new AnswerEvaluation(status, correct, Set.of());
    }

    private AnswerEvaluation evaluateSubjective(ProblemSnapshot problem, SubmittedAnswer.SubjectiveAnswer answer) {
        String normalized = normalize(answer.text());
        Set<String> acceptedAnswers = problem.acceptedSubjectiveAnswers()
                .stream()
                .map(this::normalize)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());

        AnswerStatus status = acceptedAnswers.contains(normalized) ? AnswerStatus.CORRECT : AnswerStatus.INCORRECT;
        return new AnswerEvaluation(status, Set.of(), acceptedAnswers);
    }

    private Set<Integer> intersection(Set<Integer> submitted, Set<Integer> correct) {
        return submitted.stream()
                .filter(correct::contains)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

}
