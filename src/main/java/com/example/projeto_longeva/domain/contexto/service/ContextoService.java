package com.example.projeto_longeva.domain.contexto.service;

import com.example.projeto_longeva.ai.service.LocalAIService;
import com.example.projeto_longeva.domain.contexto.model.Contexto;
import com.example.projeto_longeva.domain.contexto.repository.ContextoRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.hibernate.loader.LoaderLogging;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ContextoService {
    private final ContextoRepository contextoRepository;
    private final LocalAIService localAIService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void guardarContexto(String message) {
        try {
            // 1. Transforma o texto JSON em um objeto JsonNode navegável
            JsonNode json = objectMapper.readTree(message);

            // 2. Extrai os dados simples (supondo que o JSON tenha campos como "texto" ou "role")
            if (json.has("texto")) {
                String conteudoTexto = json.get("texto").asText();
            }

            // 3. Se o JSON for aninhado (objeto dentro de objeto), navegue pelos nós sequencialmente
            // Exemplo: {"usuario": {"chatId": "123"}, "mensagem": "Olá"}
            if (json.has("usuario") && json.get("usuario").has("chatId")) {
                String chatId = json.get("usuario").get("chatId").asText();
            }


        } catch (Exception e) {
            System.err.println("Erro ao processar o JSON: " + e.getMessage());
        }
    }
}
