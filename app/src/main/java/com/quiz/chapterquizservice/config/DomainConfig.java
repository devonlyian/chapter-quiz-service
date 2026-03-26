package com.quiz.chapterquizservice.config;

import com.quiz.chapterquizservice.submission.domain.service.AnswerEvaluator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    @Bean
    public AnswerEvaluator answerEvaluator() {
        return new AnswerEvaluator();
    }

}
