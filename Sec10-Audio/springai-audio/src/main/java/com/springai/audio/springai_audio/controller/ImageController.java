package com.springai.audio.springai_audio.controller;

import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.image.GoogleGenAiImageModel;
import org.springframework.ai.image.ImageGeneration;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ImageController {

    private final ImageModel imageModel;

    private ChatModel  chatModel;

    @Value("classpath:image.jpg")
    private Resource imageResource;

    @Autowired
    public ImageController(GoogleGenAiImageModel imageModel, GoogleGenAiChatModel chatModel) {
        this.imageModel = imageModel;
        this.chatModel = chatModel;
    }

    @GetMapping("/ai/image")
    public ResponseEntity<byte[]> generate(@RequestParam(value = "message", defaultValue = "A painting of a sunset over a mountain") String message) {
        ImagePrompt imagePrompt = new ImagePrompt(message);
        ImageResponse imageResponse = this.imageModel.call(imagePrompt);
        ImageGeneration imageGeneration = imageResponse.getResult();
        String imageData = imageGeneration.getOutput().getB64Json();
        byte[] byteimage = Base64.getDecoder().decode(imageData);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("image/jpeg"))
                .body(byteimage);
    }

    @GetMapping("/ai/itt")
    public String imageToText() throws IOException {
        byte[] imageBytes = imageResource.getContentAsByteArray();

        Media media = Media.builder()
                .mimeType(MimeTypeUtils.IMAGE_JPEG)
                .data(imageBytes)
                .build();

        UserMessage userMessage = UserMessage.builder()
                .text("Analyze this image and tell me what you can identify.")
                .media(media)
                .build();

        Prompt prompt = new Prompt(userMessage);

        ChatResponse response = chatModel.call(prompt);

        return response.getResult()
                .getOutput()
                .getText();
    }
}
