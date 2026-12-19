package com.lokanusa.backend.quiz;

import com.lokanusa.backend.user.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserAchievementRepository
        extends JpaRepository<UserAchievement, Integer> {

    boolean existsByUserAndAchievement(
            User user,
            Achievement achievement
    );

    List<UserAchievement> findByUser(
            User user
    );

    long countByUser(
            User user
    );
}