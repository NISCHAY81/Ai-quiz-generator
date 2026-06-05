package com.substring.quizes.quiz_service.repositories;

import com.substring.quizes.quiz_service.collection.Quiz;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface QuizRepo extends MongoRepository<Quiz, String> {

    List<Quiz> findByTitle(String title);
    List<Quiz> findByCategoryId(String categoryId);

}
