package com.example.projeto_longeva.ai.service;

import com.example.projeto_longeva.ai.config.LocalAiConfig;
import lombok.AllArgsConstructor;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@AllArgsConstructor
public class LocalAIService {
    private final LocalAiConfig ollamaConfig;

    private final String prompt = """
            Você é um módulo de pré-processamento de linguagem natural.
            
            Sua tarefa é analisar o texto do usuário, filtrar todo o ruído conversacional 
            (saudações, agradecimentos, pronomes desnecessários, pontuações redundantes e palavras de preenchimento) 
            e extrair apenas os elementos essenciais para processamento.
            
            Diretrizes:
            1. Extraia apenas: Intenção Principal, Entidades-chave e Parâmetros de Ação.
            2. Retorne o resultado estritamente em formato JSON em português brasileiro, sem explicações adicionais.
            3. Se a mensagem for somente "oi" ou "olá" seguido de um "tudo bem", por exemplo, considere a intenção como "Saudação"
            
            Formato de Saída:
            {
              "intencao": "<acao_principal>",
              "palavras_chave": ["<termo1>", "<termo2>"],
              "parametros": {
                "<chave>": "<valor>"
              }
            }
            
            Texto do usuário:
            "{{{mensagem_do_usuario}}}"
            """;

    public String chatOllama(String message) {
        return ollamaConfig
                .ollamaChatModel()
                .call(
                        new Prompt(prompt + message).getUserMessage()
                );
    }
}
