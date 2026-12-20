package com.springai.audio.springai_audio.controller;

import org.springframework.ai.audio.tts.Speech;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.ai.audio.tts.TextToSpeechResponse;
import org.springframework.ai.google.genai.tts.GoogleGenAiTextToSpeechModel;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api")
public class TextToSpeechController {

    private final GoogleGenAiTextToSpeechModel ttsModel;

    TextToSpeechController(GoogleGenAiTextToSpeechModel ttsModel) {
        this.ttsModel = ttsModel;
    }

    @GetMapping(value = "/ai/tts", produces = "audio/wav")
    public ResponseEntity<byte[]> synthetize(@RequestParam("text") String text) {
        System.out.println("Synthetize text: " + text);
        TextToSpeechPrompt ttsRequest = new TextToSpeechPrompt(text);
        TextToSpeechResponse response = ttsModel.call(ttsRequest);
        List<Speech> speeches= response.getResults();

        byte[] audio = speeches.stream()
                .map(Speech::getOutput)
                .reduce(new byte[0], (a, b) -> {
                    byte[] combined = Arrays.copyOf(a, a.length + b.length);
                    System.arraycopy(b, 0, combined, a.length, b.length);
                    return combined;
                });
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/wav"))
                .body(audio);
    }
}