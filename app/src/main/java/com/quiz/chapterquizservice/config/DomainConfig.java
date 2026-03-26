package com.quiz.chapterquizservice.config;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.quiz.chapterquizservice.submission.domain.service.AnswerEvaluator;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainConfig {

    private static final String SPRINGDOC_QUERYDSL_CUSTOMIZER_BEAN = "queryDslQuerydslPredicateOperationCustomizer";

    @Bean
    public AnswerEvaluator answerEvaluator() {
        return new AnswerEvaluator();
    }

    @Bean
    public JPAQueryFactory jpaQueryFactory(EntityManager entityManager) {
        return new JPAQueryFactory(entityManager);
    }

    @Bean
    public static BeanFactoryPostProcessor removeIncompatibleSpringdocQuerydslCustomizer() {
        return beanFactory -> {
            if (beanFactory instanceof BeanDefinitionRegistry registry
                    && registry.containsBeanDefinition(SPRINGDOC_QUERYDSL_CUSTOMIZER_BEAN)) {
                registry.removeBeanDefinition(SPRINGDOC_QUERYDSL_CUSTOMIZER_BEAN);
            }
        };
    }

}
