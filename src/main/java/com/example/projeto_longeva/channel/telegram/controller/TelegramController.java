package com.example.projeto_longeva.channel.telegram.controller;

import com.example.projeto_longeva.ai.service.LocalAIService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.projeto_longeva.channel.IncomingMessage;
import com.example.projeto_longeva.channel.telegram.service.TelegramService;

@RestController
@RequestMapping("/api/v1/webhook/telegram")
@AllArgsConstructor
public class TelegramController {

    private final TelegramService telegramService;
    private final LocalAIService localAIService;
    private final ObjectMapper objectMapper = new ObjectMapper(); // Adicionado para ler o JSON manualmente

    @PostMapping
    public ResponseEntity<Void> receiveUpdate(@RequestBody String rawPayload) {
        try {
            // Converte o texto puro para uma árvore JSON de forma segura
            JsonNode payload = objectMapper.readTree(rawPayload);

            // Verifica se a requisição tem a estrutura de mensagem de texto esperada
            if (!payload.has("message") || !payload.get("message").has("text")) {
                return ResponseEntity.ok().build();
            }

            // Extrai os dados navegando pelos nós do JSON
            JsonNode message = payload.get("message");
            String chatId = message.get("chat").get("id").asText();
            String firstName = message.get("from").get("first_name").asText();
            String text = message.get("text").asText();

            // Imprime no console para confirmar
            System.out.println("Nova mensagem de: " + firstName);
            System.out.println("Texto recebido: " + text);
            System.out.println("-------------------------------------------------");

            // Repassa os dados limpos para a regra de negócio. O handle é @Async:
            // o processamento segue em segundo plano e o 200 OK volta na hora.
            var incomingMessage = new IncomingMessage(chatId, firstName, text);
            telegramService.handle(incomingMessage);

        } catch (Exception e) {
            System.err.println("Erro ao processar mensagem do Telegram: " + e.getMessage());
        }

        return ResponseEntity.ok().build();
    }
}