package com.substring.quizes.quiz_service.service;

import com.substring.quizes.quiz_service.dto.CategoryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// ← removed url="http://localhost:9091/api/v1", now uses Eureka service name
@FeignClient(name = "category-service", path = "/api/v1")
public interface CategoryFeignService {

    @GetMapping("/categories")
    List<CategoryDto> findAll();

    @GetMapping("/categories/{categoryId}")
    CategoryDto findById(@PathVariable String categoryId);

    @PostMapping("/categories")
    CategoryDto create(@RequestBody CategoryDto categoryDto);

    @PutMapping("/categories/{categoryId}")
    CategoryDto update(@PathVariable String categoryId, @RequestBody CategoryDto categoryDto);

    @DeleteMapping("/categories/{categoryId}")
    void delete(@PathVariable String categoryId);
}