package com.lokanusa.backend.quiz;

import com.lokanusa.backend.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizAttemptService {

    private final QuizAttemptRepository quizAttemptRepository;
    private final QuizLevelService quizLevelService;

    public void save(
            QuizAttempt attempt
    ){

        quizAttemptRepository.save(
                attempt
        );
    }

    public List<QuizAttempt> getByUser(
            User user
    ){

        return quizAttemptRepository.findByUser(
                user
        );
    }
    public boolean isUnlocked(
            User user,
            QuizLevel level
    ){

        if(user == null){

            return false;
        }

        if(level.getLevelNumber() == 1){

            return true;
        }

        QuizLevel previousLevel =
                quizLevelService.getPreviousLevel(
                        level
                );

        if(previousLevel == null){

            return true;
        }

        return hasPassed(
                user,
                previousLevel
        );
    }
    public boolean hasPassed(
            User user,
            QuizLevel level
    ){

        return quizAttemptRepository
                .existsByUserAndQuizLevelAndPassed(
                        user,
                        level,
                        true
                );
    }
    public boolean hasCompleted(
            User user,
            QuizLevel level
    ){

        return hasPassed(
                user,
                level
        );
    }

}