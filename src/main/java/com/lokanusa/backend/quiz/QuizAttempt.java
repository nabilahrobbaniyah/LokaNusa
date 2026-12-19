package com.lokanusa.backend.quiz;

import com.lokanusa.backend.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private Integer score;

    private Integer totalQuestions;

    @ManyToOne
    private User user;

    @ManyToOne
    private QuizLevel quizLevel;

    private Boolean passed;

    private LocalDateTime attemptedAt;
}