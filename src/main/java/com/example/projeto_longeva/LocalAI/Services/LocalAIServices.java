package com.example.projeto_longeva.LocalAI.Services;

import com.example.projeto_longeva.LocalAI.LocalAiConfig;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LocalAIServices {
    private final LocalAiConfig ollamaConfig;

    public LocalAIServices(LocalAiConfig ollamaConfig) {
        this.ollamaConfig = ollamaConfig;
    }

    private final String prompt = """
            Você é um módulo de pré-processamento de linguagem natural.
            
            Sua tarefa é analisar o texto do usuário, filtrar todo o ruído conversacional 
            (saudações, agradecimentos, pronomes desnecessários, pontuações redundantes e palavras de preenchimento) 
            e extrair apenas os elementos essenciais para processamento.
            
            Diretrizes:
            1. Ignore saudações (ex: "olá", "bom dia"), despedidas e formalidades (a não ser que a mensagem seja apenas uma saudação
            como "olá, tudo bem?").
            2. Extraia apenas: Intenção Principal, Entidades-chave e Parâmetros de Ação.
            3. Retorne o resultado estritamente em formato JSON, sem explicações adicionais.
            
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



    public String chat(String message) {
        return ollamaConfig
                .ollamaChatModel()
                .call(
                        new Prompt(prompt + message).getUserMessage()
                );
    }

}
