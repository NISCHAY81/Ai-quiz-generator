package com.substring.quizes.quiz_service.service;

import com.substring.quizes.quiz_service.dto.QuestionDto;
import com.substring.quizes.quiz_service.function.QuizDto;

import java.util.List;

public interface QuestionGenerator {

    void generateAndSaveQuestions(QuizDto  quizDto)  ;
    List<QuestionDto> generateQuestions(String quizName, int numberOfQuestions, String description);


}
