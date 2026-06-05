package com.substring.quizes.quiz_service.function;

import com.substring.quizes.quiz_service.service.QuestionGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;
import java.util.function.Function;

@Configuration
public class QuizService {
   private Logger logger = LoggerFactory.getLogger(QuizService.class);

   @Autowired
  private QuestionGenerator questionGenerator;


    @Bean(name = "getQuizBinding")
    public Function<QuizDto, String> getQuizBinding() {
     return quizDto -> {
         System.out.println("Quiz creates event received");
         System.out.println(quizDto.getTitle());
         System.out.println(quizDto.getId());
         System.out.println(quizDto.getDescription());
         this.questionGenerator.generateAndSaveQuestions(quizDto);
         return "Quiz created successfully";
     };
    }
}
