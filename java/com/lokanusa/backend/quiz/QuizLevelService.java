package com.lokanusa.backend.quiz;

import com.lokanusa.backend.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizLevelService {

    private final QuizLevelRepository quizLevelRepository;

    public void save(
            QuizLevel quizLevel,
            User contributor
    ){

        quizLevel.setContributor(
                contributor
        );

        quizLevel.setStatus(
                QuizStatus.PENDING_EXPERT
        );
        if(quizLevelRepository
                .existsByCategoryAndLevelNumber(
                        quizLevel.getCategory(),
                        quizLevel.getLevelNumber()
                )){

            throw new RuntimeException(
                    "Level sudah ada pada kategori ini"
            );
        }
        quizLevelRepository.save(
                quizLevel
        );
    }

    public List<QuizLevel> getAll(){

        return quizLevelRepository.findAll();
    }

    public QuizLevel getById(
            Integer id
    ){

        return quizLevelRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Quiz level not found"
                        ));
    }

    public void delete(
            Integer id
    ){

        quizLevelRepository.deleteById(
                id
        );
    }

    public List<QuizLevel> getPendingLevels(){

        return quizLevelRepository.findByStatus(
                QuizStatus.PENDING_EXPERT
        );
    }

    public void updateStatus(
            Integer levelId,
            QuizStatus status
    ){

        QuizLevel level =
                getById(levelId);

        level.setStatus(status);

        quizLevelRepository.save(
                level
        );
    }

    public void requestRevision(
            Integer levelId,
            String notes
    ){

        QuizLevel level =
                getById(levelId);

        level.setStatus(
                QuizStatus.REVISION_REQUIRED
        );

        level.setReviewNotes(
                notes
        );

        quizLevelRepository.save(
                level
        );
    }

    public List<QuizLevel> getByCategory(
            QuizCategory category
    ){

        return quizLevelRepository.findByCategory(
                category
        );
    }

    public QuizLevel getPreviousLevel(
            QuizLevel currentLevel
    ){

        if(currentLevel.getLevelNumber() <= 1){

            return null;
        }

        return quizLevelRepository
                .findByCategoryAndLevelNumber(
                        currentLevel.getCategory(),
                        currentLevel.getLevelNumber() - 1
                )
                .orElse(null);
    }

    public void update(
            Integer id,
            QuizLevel updatedLevel
    ){

        QuizLevel level =
                getById(id);

        boolean duplicateLevel =
                quizLevelRepository
                        .existsByCategoryAndLevelNumber(
                                updatedLevel.getCategory(),
                                updatedLevel.getLevelNumber()
                        );

        boolean changingToOwnValue =
                level.getCategory().getId()
                        .equals(updatedLevel.getCategory().getId())
                        &&
                        level.getLevelNumber()
                                .equals(updatedLevel.getLevelNumber());

        if(duplicateLevel &&
                !changingToOwnValue){

            throw new RuntimeException(
                    "Level sudah ada pada kategori ini"
            );
        }

        level.setTitle(
                updatedLevel.getTitle()
        );

        level.setDescription(
                updatedLevel.getDescription()
        );

        level.setMaterial(
                updatedLevel.getMaterial()
        );

        level.setLevelNumber(
                updatedLevel.getLevelNumber()
        );

        level.setCategory(
                updatedLevel.getCategory()
        );

        if(level.getStatus() ==
                QuizStatus.REVISION_REQUIRED){

            level.setStatus(
                    QuizStatus.PENDING_EXPERT
            );

            level.setReviewNotes(
                    null
            );
        }

        quizLevelRepository.save(
                level
        );
    }
}