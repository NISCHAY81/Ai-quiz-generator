package com.substring.quizes.quiz_service.functions;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

@Configuration
public class InformationService {

    @Bean
    public Supplier<String> getInformation() {
        return () -> "Hello World!";
    }

    @Bean
    public Function<Information, String> consumeInformation() {
        return (Information -> {
            System.out.println(Information.name());
            System.out.println(Information.phone());
            return "Information processed name: " + Information.name() + ", phone number: " + Information.phone();
        });
    }

    @Bean
    public Consumer<String> acknowledgeInformation() {
        return information -> {
            System.out.println("acknowledgement received " + information);
        };
    }
}
