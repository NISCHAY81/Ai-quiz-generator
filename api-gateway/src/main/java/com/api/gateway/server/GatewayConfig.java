package com.api.gateway.server;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import reactor.core.publisher.Mono;

import java.time.Duration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {

        return builder.routes()

                .route("category-service", r ->

                        r.path("/categories/**")

                                .filters(f ->

                                        f.rewritePath("/categories(?<segment>/?.*)", "/api/v1/categories${segment}")

                                                .circuitBreaker(c -> c.setName("quizServiceCB").setFallbackUri("forward:/categoryFallback"))

                                                .requestRateLimiter(c -> c.setRateLimiter(redisRateLimiter()).setKeyResolver(userKeyResolver())))

                                .uri("lb://category-service"))

                .route("quiz-service", r ->
                        r.path("/quizzes/**")
                                .filters(f ->
                                        f.rewritePath("/quizzes(?<segment>/?.*)", "/api/v1/quizzes${segment}")
                                                .retry(retry -> retry
                                                        .setMethods(HttpMethod.GET)
                                                        .setRetries(3)
                                                        .setBackoff(Duration.ofMillis(100), Duration.ofMillis(1000), 2, true)))
                                .uri("lb://quiz-service"))

                .build();
    }

    @Bean
    public KeyResolver userKeyResolver() {

        return exchange -> Mono.just(

                exchange.getRequest().getRemoteAddress().getAddress().getHostAddress());
    }

    @Bean
    public RedisRateLimiter redisRateLimiter() {
        return new RedisRateLimiter(5, 5);
    }
}