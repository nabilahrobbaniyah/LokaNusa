package com.lokanusa.backend.quiz;

import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizCategoryRepository
        extends JpaRepository<QuizCategory, Integer> {
}