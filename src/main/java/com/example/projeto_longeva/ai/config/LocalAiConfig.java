package com.example.projeto_longeva.ai.config;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LocalAiConfig {

    @Bean
    public ChatModel ollamaChatModel() {
        var ollamaApi = OllamaApi.builder()
                .baseUrl("http://localhost:11434")
                .build();

        return OllamaChatModel.builder()
                .ollamaApi(ollamaApi)
                .options(
                        OllamaChatOptions
                                .builder()
                                .model("mistral")
                                .temperature(0.7)
                                .build())
                .build();
    }
}