package com.substring.quizes.quiz_service.Repository;

import com.substring.quizes.quiz_service.collection.Question;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface QuestionRepo extends MongoRepository<Question,String> {
}
