package com.example.chatbot.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final WebClient webClient;

    public ChatController(@Value("${ollama.api.url:http://ollama:11434/api/generate}") String ollamaApiUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(ollamaApiUrl.replace("/api/generate", ""))
                .build();
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody Map<String, String> request) {
        String userMessage = request.get("message");

        Map<String, Object> ollamaRequest = Map.of(
                "model", "llama3.2:latest",
                "prompt", userMessage,
                "stream", true   // IMPORTANT: enable streaming
        );

        return webClient.post()
                .uri("/api/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(ollamaRequest)
                .retrieve()
                .bodyToFlux(String.class) // Ollama sends JSON lines
                .map(line -> {
                    // Extract "response" field from each JSON chunk
                    if (line.contains("\"response\"")) {
                        int start = line.indexOf("\"response\":\"") + 12;
                        int end = line.indexOf("\"", start);
                        if (start > 0 && end > start) {
                            return line.substring(start, end);
                        }
                    }
                    return "";
                });
    }
}
