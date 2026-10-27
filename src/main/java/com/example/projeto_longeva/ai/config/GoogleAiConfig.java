package com.example.projeto_longeva.ai.config;

import com.google.genai.Client;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
import org.springframework.ai.model.tool.DefaultToolCallingManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;

@Configuration
public class GoogleAiConfig {
    @Bean
    public ChatModel googleGenaiModel() {
        Client genAiClient = Client.builder()
                .apiKey(System.getenv("GOOGLE_GENAI_KEY"))
                .build();

        return new GoogleGenAiChatModel(genAiClient,
                GoogleGenAiChatOptions.builder()
                        .temperature(0.7)
                        .model(GoogleGenAiChatModel.ChatModel.GEMINI_2_5_FLASH)
                        .build(),
                DefaultToolCallingManager.builder().build(),
                new RetryTemplate(RetryPolicy.withDefaults()),
                ObservationRegistry.NOOP);
    }
}
