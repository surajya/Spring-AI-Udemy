package com.sp.springaievaluator.controller;

import com.google.api.client.util.Value;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SpringAiEvaluator {

    private ChatClient chatClient;

    @Value("classpath:/HR.st")
    Resource hrTemplate;


    public SpringAiEvaluator(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    @GetMapping("/chat")
    public String chat(@RequestParam("message") String message) {
        return chatClient.prompt()
                .user(message)
                .call().content();
    }

    @GetMapping("/promt-stuff")
    public String promptSuffing(@RequestParam("message") String message) {
        return chatClient.prompt()
                .system(hrTemplate)
                .user(message)
                .call().content();
    }


}
