package com.lokanusa.backend.quiz;

import com.lokanusa.backend.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AchievementService {

    private final AchievementRepository achievementRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    public void checkAchievements(
            User user
    ){

        long completedLevels =
                quizAttemptRepository
                        .countByUserAndPassed(
                                user,
                                true
                        );

        grantAchievement(
                user,
                1,
                completedLevels >= 1
        );

        grantAchievement(
                user,
                2,
                completedLevels >= 5
        );

        grantAchievement(
                user,
                3,
                completedLevels >= 10
        );
    }

    private void grantAchievement(
            User user,
            Integer achievementId,
            boolean condition
    ){

        if(!condition){

            return;
        }

        Achievement achievement =
                achievementRepository
                        .findById(
                                achievementId
                        )
                        .orElse(null);

        if(achievement == null){

            return;
        }

        if(userAchievementRepository
                .existsByUserAndAchievement(
                        user,
                        achievement
                )){

            return;
        }

        userAchievementRepository.save(
                UserAchievement.builder()
                        .user(user)
                        .achievement(achievement)
                        .earnedAt(
                                LocalDateTime.now()
                        )
                        .build()
        );
    }
}