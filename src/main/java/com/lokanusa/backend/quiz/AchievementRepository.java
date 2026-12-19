package com.lokanusa.backend.quiz;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AchievementRepository
        extends JpaRepository<Achievement, Integer> {
}