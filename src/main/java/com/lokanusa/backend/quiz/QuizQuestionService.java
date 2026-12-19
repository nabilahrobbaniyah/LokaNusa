package com.lokanusa.backend.quiz;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizQuestionService {

    private final QuizQuestionRepository quizQuestionRepository;

    public void save(
            QuizQuestion quizQuestion
    ){

        quizQuestionRepository.save(
                quizQuestion
        );
    }

    public List<QuizQuestion> getAll(){

        return quizQuestionRepository.findAll();
    }

    public QuizQuestion getById(
            Integer id
    ){

        return quizQuestionRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Quiz question not found"
                        ));
    }

    public List<QuizQuestion> getByLevel(
            QuizLevel quizLevel
    ){

        return quizQuestionRepository.findByQuizLevel(
                quizLevel
        );
    }

    public void delete(
            Integer id
    ){

        quizQuestionRepository.deleteById(
                id
        );
    }
    public long countByLevel(
            QuizLevel level
    ){
        return quizQuestionRepository
                .findByQuizLevel(level)
                .size();
    }
    public void update(
            Integer id,
            QuizQuestion updatedQuestion
    ){

        QuizQuestion question =
                getById(id);

        question.setQuestion(
                updatedQuestion.getQuestion()
        );

        question.setOptionA(
                updatedQuestion.getOptionA()
        );

        question.setOptionB(
                updatedQuestion.getOptionB()
        );

        question.setOptionC(
                updatedQuestion.getOptionC()
        );

        question.setOptionD(
                updatedQuestion.getOptionD()
        );

        question.setCorrectAnswer(
                updatedQuestion.getCorrectAnswer()
        );

        quizQuestionRepository.save(
                question
        );
    }
}

