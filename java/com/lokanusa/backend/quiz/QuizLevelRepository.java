package com.lokanusa.backend.quiz;

import com.lokanusa.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuizLevelRepository
        extends JpaRepository<QuizLevel, Integer> {

    List<QuizLevel> findByStatus(
            QuizStatus status
    );

    long countByStatus(
            QuizStatus status
    );

    List<QuizLevel> findByContributor(
            User contributor
    );

    List<QuizLevel> findByCategory(
            QuizCategory category
    );

    Optional<QuizLevel> findByCategoryAndLevelNumber(
            QuizCategory category,
            Integer levelNumber
    );
    boolean existsByCategoryAndLevelNumber(
            QuizCategory category,
            Integer levelNumber
    );
}