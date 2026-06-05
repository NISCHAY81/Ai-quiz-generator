package com.substring.quizes.quiz_service.service.impl;

import com.substring.quizes.quiz_service.collection.Quiz;
import com.substring.quizes.quiz_service.dto.CategoryDto;
import com.substring.quizes.quiz_service.dto.QuizDto;
import com.substring.quizes.quiz_service.repositories.QuizRepo;
import com.substring.quizes.quiz_service.service.CategoryFeignService;
import com.substring.quizes.quiz_service.service.QuizService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class QuizServiceImpl implements QuizService {
    private static final String CB_NAME = "quizServiceCB";
    private final Logger logger = LoggerFactory.getLogger(QuizServiceImpl.class);
    private final QuizRepo quizRepo;
    private final ModelMapper modelMapper;
    private final CategoryFeignService categoryFeignService;
    private final StreamBridge streamBridge;

    public QuizServiceImpl(QuizRepo quizRepo, ModelMapper modelMapper, CategoryFeignService categoryFeignService, StreamBridge streamBridge) {
        this.quizRepo = quizRepo;
        this.modelMapper = modelMapper;
        this.categoryFeignService = categoryFeignService;
        this.streamBridge = streamBridge;
    }


    @Override
    public QuizDto create(QuizDto quizDto) {

        try {

            CategoryDto category =
                    categoryFeignService.findById(
                            quizDto.getCategoryId()
                    );

            if (category == null) {
                throw new RuntimeException("Category not found");
            }

            Quiz quiz = modelMapper.map(quizDto, Quiz.class);

            quiz.setId(UUID.randomUUID().toString());

            Quiz savedQuiz = quizRepo.save(quiz);

            QuizDto dto = modelMapper.map(savedQuiz, QuizDto.class);

            dto.setCategory(category);

            publishQuizCreatedEvent(dto);

            return dto;

        } catch (Exception ex) {

            ex.printStackTrace();

            throw new RuntimeException(
                    "Error while creating quiz : "
                            + ex.getMessage()
            );
        }
    }

    // quiz created event to publish kar diya
    private void publishQuizCreatedEvent(QuizDto quizDto) {
        logger.info("Publishing quiz created event");
        boolean success = streamBridge.send("quizCreatedBinding-out-0", quizDto);
        if (success) {
            logger.info("Event published successfully to broker");
        } else {
            logger.error("Failed to publish event to broker");
        }
    }

    @Override
    public QuizDto update(String quizId, QuizDto quizDto) {
        Quiz quiz = quizRepo.findById(quizId).orElseThrow(() -> new RuntimeException("Quiz not found"));
        quiz.setTitle(quizDto.getTitle());
        quiz.setDescription(quizDto.getDescription());
        quiz.setMaxMarks(quizDto.getMaxMarks());
        quiz.setTimeLimit(quizDto.getTimeLimit());
        quiz.setCreatedBy(quizDto.getCreatedBy());
        quiz.setNoOfQuestions(quizDto.getNoOfQuestions());
        quiz.setImageUrl(quizDto.getImageUrl());
        quiz.setLive(quizDto.getLive());
        quiz.setPassingMarks(quizDto.getPassingMarks());
        quiz.setCategoryId(quizDto.getCategoryId());
        Quiz updatedQuiz = quizRepo.save(quiz);
        return modelMapper.map(updatedQuiz, QuizDto.class);
    }

    @Override
    public void delete(String quizId) {
        Quiz quiz = quizRepo.findById(quizId).orElseThrow(() -> new RuntimeException("Quiz not found"));
        quizRepo.delete(quiz);
    }

    @Override
    @CircuitBreaker(name = CB_NAME, fallbackMethod = "findAllFallback")
    public List<QuizDto> findAll() {
        return quizRepo.findAll().stream().map(quiz -> {
            QuizDto dto = modelMapper.map(quiz, QuizDto.class);
            dto.setCategory(categoryFeignService.findById(quiz.getCategoryId()));
            return dto;
        }).toList();
    }

    public List<QuizDto> findAllFallback(Throwable ex) {
        logger.warn("Fallback triggered : {}", ex.getMessage());
        return quizRepo.findAll().stream().map(quiz -> modelMapper.map(quiz, QuizDto.class)).toList();
    }

    @Override
    @CircuitBreaker(name = CB_NAME, fallbackMethod = "findByIdFallback")
    public QuizDto findById(String quizId) {
        Quiz quiz = quizRepo.findById(quizId).orElseThrow(() -> new RuntimeException("Quiz not found"));
        QuizDto dto = modelMapper.map(quiz, QuizDto.class);
        dto.setCategory(categoryFeignService.findById(quiz.getCategoryId()));
        return dto;
    }

    public QuizDto findByIdFallback(String quizId, Throwable ex) {
        logger.warn("Fallback triggered : {}", ex.getMessage());
        Quiz quiz = quizRepo.findById(quizId).orElseThrow(() -> new RuntimeException("Quiz not found"));
        return modelMapper.map(quiz, QuizDto.class);
    }

    @Override
    public List<QuizDto> findByCategoryId(String categoryId) {
        return quizRepo.findByCategoryId(categoryId).stream().map(quiz -> {
            QuizDto dto = modelMapper.map(quiz, QuizDto.class);
            dto.setCategory(categoryFeignService.findById(quiz.getCategoryId()));
            return dto;
        }).toList();
    }
}