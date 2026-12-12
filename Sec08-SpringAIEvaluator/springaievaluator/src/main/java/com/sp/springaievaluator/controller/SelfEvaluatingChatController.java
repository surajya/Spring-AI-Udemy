package com.sp.springaievaluator.controller;

import com.sp.springaievaluator.exception.InvalidAnswerException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;

@RestController
public class SelfEvaluatingChatController {

    private ChatClient chatClient;

    @Value("classpath:/promptTemplates/hrPolicy.st")
    Resource hrPlicyTemplate;

    private FactCheckingEvaluator factCheckingEvaluator;


    public SelfEvaluatingChatController(ChatClient.Builder builder, @Value("classpath:/promptTemplates/factcheck.st")  Resource factCheckTemplate) throws IOException {
        this.chatClient = builder
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
        this.factCheckingEvaluator = FactCheckingEvaluator.builder(builder)
                .evaluationPrompt(factCheckTemplate.getContentAsString(Charset.defaultCharset()))
                .build();
    }

    @GetMapping("/evaluate/chat")
    @Retryable(retryFor =  InvalidAnswerException.class, maxAttempts = 2)
    public String chat(@RequestParam("message") String message) {
        String response = chatClient.prompt()
                .user(message)
                .call().content();

        validateAnswer(message, response);
        return response;
    }

    @GetMapping("/evaluate/prompt-stuff")
    public String promptStuffing(@RequestParam("message") String message) {
        return chatClient.prompt()
                .system(hrPlicyTemplate)
                .user(message)
                .call().content();
    }

    private void validateAnswer(String question, String answer) {
        EvaluationRequest evaluationRequest = new EvaluationRequest(question, List.of(), answer);
        EvaluationResponse response = factCheckingEvaluator.evaluate(evaluationRequest);
        if(!(response.isPass())){
            throw new InvalidAnswerException(question, answer);
        }

    }

    @Recover
    public String recover(InvalidAnswerException exception){
        return "Sorry, I can not answer of this question. please can you rephrase it";
    }

}
