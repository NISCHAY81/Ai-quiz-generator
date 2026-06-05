package com.substring.quiz.category;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.TimeZone;

@SpringBootApplication
public class QuizServiceApplication {

	public static void main(String[] args) {
		TimeZone.setDefault(TimeZone.getTimeZone("UTC")); // ← add this as the FIRST line
		SpringApplication.run(QuizServiceApplication.class, args);
	}
}