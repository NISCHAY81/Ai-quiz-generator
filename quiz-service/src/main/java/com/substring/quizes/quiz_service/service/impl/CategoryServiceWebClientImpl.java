package com.substring.quizes.quiz_service.service.impl;

import com.substring.quizes.quiz_service.dto.CategoryDto;
import com.substring.quizes.quiz_service.service.CategoryService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Service
public class CategoryServiceWebClientImpl implements CategoryService {

    private Logger logger = LoggerFactory.getLogger(CategoryServiceWebClientImpl.class);
    private final WebClient webClient;
    private final RestTemplate restTemplate;
    private final ModelMapper modelMapper;

    public CategoryServiceWebClientImpl(WebClient.Builder webClientBuilder,
                                        RestTemplate restTemplate,
                                        ModelMapper modelMapper) {
        this.restTemplate = restTemplate;
        this.modelMapper = modelMapper;
        // ← service name instead of localhost:9091
        this.webClient = webClientBuilder.baseUrl("http://category-service").build();
    }

    @Override
    public CategoryDto findById(String categoryId) {
        try {
            logger.info(">>> Fetching category with id: {}", categoryId);
            CategoryDto categoryDto = webClient.get()
                    .uri("/api/v1/categories/{categoryId}", categoryId)
                    .retrieve()
                    .bodyToMono(CategoryDto.class)
                    .block();
            logger.info(">>> Category fetched: {}", categoryDto);
            return categoryDto;

        } catch (WebClientResponseException e) {
            if (e.getStatusCode().equals(HttpStatus.NOT_FOUND)) {
                logger.error(">>> Category not found for id: {}", categoryId);
            } else {
                logger.error(">>> Error fetching category: status={}, body={}",
                        e.getStatusCode(), e.getResponseBodyAsString());
            }
        } catch (WebClientRequestException e) {
            // connection refused, DNS failure, timeout — was completely invisible before
            logger.error(">>> Could not reach category-service: {}", e.getMessage());
        }
        return null;
    }

    @Override
    public List<CategoryDto> findAll() {
        try {
            return webClient.get()
                    .uri("/api/v1/categories")
                    .retrieve()
                    .bodyToFlux(CategoryDto.class)
                    .collectList()
                    .block();
        } catch (WebClientRequestException e) {
            logger.error(">>> Could not reach category-service: {}", e.getMessage());
            return List.of();
        }
    }

    @Override
    public CategoryDto create(CategoryDto categoryDto) {
        return webClient.post()
                .uri("/api/v1/categories")
                .bodyValue(categoryDto)
                .retrieve()
                .bodyToMono(CategoryDto.class)
                .block();
    }

    @Override
    public CategoryDto update(String categoryId, CategoryDto categoryDto) {
        return webClient.put()
                // ← was broken before: .uri("/api/v1/categories/", categoryId)
                .uri("/api/v1/categories/{categoryId}", categoryId)
                .bodyValue(categoryDto)
                .retrieve()
                .bodyToMono(CategoryDto.class)
                .block();
    }

    @Override
    public void delete(String categoryId) {
        webClient.delete()
                .uri("/api/v1/categories/{categoryId}", categoryId)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}