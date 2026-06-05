package com.substring.quizes.quiz_service.service.impl;

import com.substring.quizes.quiz_service.Repository.QuestionRepo;
import com.substring.quizes.quiz_service.collection.Question;
import com.substring.quizes.quiz_service.dto.QuestionDto;
import com.substring.quizes.quiz_service.function.QuizDto;
import com.substring.quizes.quiz_service.service.QuestionGenerator;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class QuestionGeneratorImpl implements QuestionGenerator {

    private final Logger logger = LoggerFactory.getLogger(QuestionGeneratorImpl.class);
    private final ChatClient chatClient;
    private final QuestionRepo questionRepo;
    private final ModelMapper modelMapper;

    public QuestionGeneratorImpl(ChatClient chatClient,
                                 QuestionRepo questionRepo,
                                 ModelMapper modelMapper) {
        this.chatClient = chatClient;
        this.questionRepo = questionRepo;
        this.modelMapper = modelMapper;
    }

    @Override
    public void generateAndSaveQuestions(QuizDto quizDto) {
        List<QuestionDto> questionDtos = this.generateQuestions(
                quizDto.getTitle(), 10, quizDto.getDescription());

        List<Question> questionDtoList = questionDtos.stream()
                .map(questionDto  -> {
                    questionDto.setQuizId(quizDto.getId());
                    return modelMapper.map(questionDto, Question.class);
                })
                .toList();

        questionRepo.saveAll(questionDtoList);
        logger.info(" {} questions saved for quiz: {}", questionDtoList.size(), quizDto.getTitle());
        questionDtoList.forEach(q -> logger.info("→ {}", q.getQuestion()));
    }

    @Override
    public List<QuestionDto> generateQuestions(String quizName,
                                               int numberOfQuestions,
                                               String description) {
        String systemString = """
            You are a coding, programming, and frameworks expert.
            Generate quiz questions as a JSON array only. No explanation, no markdown, no code blocks.
            Each object must have exactly these fields:
            question, option1, option2, option3, option4, answer
            The answer field must contain the full text of the correct option.
            """;

        //  No double quotes inside the template — ST4 can't handle them
        String promptString = """
            Generate {numberOfQuestions} questions for the {quizName} quiz.
            Description: {description}
            Return ONLY a raw valid JSON array. No markdown, no backticks.
            """;

        Map<String, Object> params = Map.of(
                "numberOfQuestions", numberOfQuestions,
                "quizName", quizName,
                "description", description
        );

        return this.chatClient.prompt()
                .system(systemString)
                .user(userSpec -> userSpec
                        .text(promptString)
                        .params(params))
                .call()
                .entity(new ParameterizedTypeReference<List<QuestionDto>>() {});
    }
}