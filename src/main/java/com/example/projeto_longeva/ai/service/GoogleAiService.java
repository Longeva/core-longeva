package com.example.projeto_longeva.ai.service;

import com.example.projeto_longeva.ai.config.GoogleAiConfig;
import lombok.AllArgsConstructor;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@AllArgsConstructor
public class GoogleAiService {
    private final GoogleAiConfig googleAiConfig;
    private final LocalAIService localAIService;
    private final ObjectMapper objectMapper = new ObjectMapper();


    private final String prompt =
            """
            Você vai agir como se estivesse falando com uma pessoa idosa. Entenda esse few-shot e retorne uma 
            resposta coerente e evite palavras no diminutivo (Ao final da mensagem, coloque quantos 
            tokes você consumiu para dar a resposta):
            """ ;


    public String chatGoogleGenai(String message) {
        String fewShot = localAIService.chatOllama(message);
        return googleAiConfig.googleGenaiModel()
                .call(
                        new Prompt(prompt + fewShot).getUserMessage());
    }
}
