package com.lokanusa.backend.quiz;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizQuestionRepository
        extends JpaRepository<QuizQuestion, Integer> {

    List<QuizQuestion> findByQuizLevel(
            QuizLevel quizLevel
    );

}
