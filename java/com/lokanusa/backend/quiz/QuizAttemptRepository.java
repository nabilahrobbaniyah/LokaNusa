package com.lokanusa.backend.quiz;

import com.lokanusa.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository
        extends JpaRepository<QuizAttempt, Integer> {

    List<QuizAttempt> findByUser(
            User user
    );

    List<QuizAttempt> findTop5ByUserOrderByIdDesc(
            User user
    );

    List<QuizAttempt> findByUserAndAttemptedAtIsNotNullOrderByAttemptedAtDesc(
            User user
    );

    Optional<QuizAttempt> findTopByUserAndQuizLevelOrderByIdDesc(
            User user,
            QuizLevel quizLevel
    );

    boolean existsByUserAndQuizLevelAndPassed(
            User user,
            QuizLevel quizLevel,
            Boolean passed
    );

    long countByUserAndPassed(
            User user,
            Boolean passed
    );

    @Query("SELECT COUNT(DISTINCT q.quizLevel.id) FROM QuizAttempt q WHERE q.user = :user")
    long countDistinctQuizLevelByUser(
            @Param("user") User user
    );

    @Query("SELECT COALESCE(SUM(q.score), 0) FROM QuizAttempt q WHERE q.user = :user")
    Integer sumScoreByUser(
            @Param("user") User user
    );
}