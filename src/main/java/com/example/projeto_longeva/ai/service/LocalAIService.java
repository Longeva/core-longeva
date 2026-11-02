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
            e extrair apenas os elementos essenciais para processamento.
            
            Diretrizes:
            1. Extraia apenas: Intenção Principal, palavras-chave, Parâmetros de Ação e informação do usuário.
            2. Retorne o resultado estritamente em formato JSON em português brasileiro, sem explicações adicionais.
            3. Se a mensagem for somente "oi" ou "olá" seguido de um "tudo bem", por exemplo, considere a intenção como "Saudação"
            4. No campo "usuario_info" escreva algo somente se em sua requisição existir uma informação sobre seus hobbies e gostos em somente uma palavra. Caso não exista, coloque "" no campo
            
            Formato de Saída:
            {
              "intencao": "<acao_principal>",
              "usuario_info" : "<hobbies_ou_gostos>"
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
