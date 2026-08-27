package com.example.projeto_longeva.WebAI.Services;

import com.example.projeto_longeva.LocalAI.Controller.LocalAIController;
import com.example.projeto_longeva.WebAI.GoogleAiConfig;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

@Service
public class GoogleAiServices {
    private final GoogleAiConfig googleAiConfig;

    @Autowired
    private LocalAIController localAIController;

    public GoogleAiServices(GoogleAiConfig googleAiConfig) {
        this.googleAiConfig = googleAiConfig;
    }

    public String chatGoogleGenai(String message) {
        return googleAiConfig.googleGenaiModel()
                .call(
                        new Prompt("""
                                Você vai agir como se estivesse falando com uma pessoa idosa. Entenda esse few-shot e retorne uma 
                                resposta coerente (Ao final da mensagem, coloque quantos tokes você consumiu para dar a resposta)
                                """
                                + localAIController.chat(message))
                                .getUserMessage()
                );
    }
}
