package com.substring.quizes.quiz_service.Controllers;

import com.substring.quizes.quiz_service.dto.QuizDto;
import com.substring.quizes.quiz_service.service.QuizService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/quizzes")
public class QuizController {
    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping
    public ResponseEntity<QuizDto> createQuiz(@RequestBody QuizDto quizDto) {
        return new ResponseEntity<>(quizService.create(quizDto), HttpStatus.CREATED);
    }

    @PutMapping("/{quizId}")
    public ResponseEntity<QuizDto> updateQuiz(@PathVariable String quizId, @RequestBody QuizDto quizDto) {
        return new ResponseEntity<>(quizService.update(quizId, quizDto), HttpStatus.OK);
    }

    @DeleteMapping("/{quizId}")
    public ResponseEntity<Void> deleteQuiz(@PathVariable String quizId) {
        quizService.delete(quizId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{quizId}")
    public ResponseEntity<QuizDto> findById(@PathVariable String quizId) {
        return new ResponseEntity<>(quizService.findById(quizId), HttpStatus.OK);
    }

    @GetMapping
    @CircuitBreaker(name = "quizServiceCB", fallbackMethod = "quizFallback")
    public ResponseEntity<List<QuizDto>> findAll() {
        return new ResponseEntity<>(quizService.findAll(), HttpStatus.OK);
    }

    public ResponseEntity<List<QuizDto>> quizFallback(Throwable ex) {
        System.out.println("Fallback triggered : " + ex.getMessage());
        return new ResponseEntity<>(List.of(), HttpStatus.SERVICE_UNAVAILABLE);
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<QuizDto>> findByCategoryId(@PathVariable String categoryId) {
        return new ResponseEntity<>(quizService.findByCategoryId(categoryId), HttpStatus.OK);
    }
}