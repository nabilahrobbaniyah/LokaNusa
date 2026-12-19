package com.lokanusa.backend.quiz;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class QuizCategoryService {

    private final QuizCategoryRepository quizCategoryRepository;

    public List<QuizCategory> getAll(){

        return quizCategoryRepository.findAll();
    }

    public QuizCategory getById(
            Integer id
    ){

        return quizCategoryRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Quiz category not found"
                        ));
    }
}