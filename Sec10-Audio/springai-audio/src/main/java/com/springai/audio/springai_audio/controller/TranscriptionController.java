package com.springai.audio.springai_audio.controller;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.audio.transcription.AudioTranscriptionResponse;
import org.springframework.ai.google.genai.transcription.GoogleGenAiTranscriptionModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TranscriptionController {

    private final GoogleGenAiTranscriptionModel transcriptionModel;

    //@Value("classpath:springai-audio.mp3")
    @Value("classpath:russian-lang.ogg")
    private Resource audioFile;

    TranscriptionController(GoogleGenAiTranscriptionModel transcriptionModel) {
        this.transcriptionModel = transcriptionModel;
    }

    @GetMapping("/ai/transcription")
    public String transcribe() {
        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(this.audioFile);
        AudioTranscriptionResponse response = this.transcriptionModel.call(prompt);
        return response.getResult().getOutput();
    }
}
