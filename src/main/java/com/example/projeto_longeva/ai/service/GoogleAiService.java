package com.example.projeto_longeva.ai.service;

import com.example.projeto_longeva.ai.config.GoogleAiConfig;
import com.example.projeto_longeva.domain.contexto.model.Contexto;
import com.example.projeto_longeva.domain.contexto.repository.ContextoRepository;
import com.example.projeto_longeva.domain.contexto.service.ContextoService;
import com.example.projeto_longeva.domain.usuario.model.Usuario;
import lombok.AllArgsConstructor;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@AllArgsConstructor
public class GoogleAiService {

    private final GoogleAiConfig googleAiConfig;
    private final LocalAIService localAIService;
    private final ContextoService contextoService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Método principal chamado pelo TelegramService
    public String chatGoogleGenai(Usuario usuario, String mensagemAtual) {
        Contexto contexto = usuario.getContexto();

        // 1. Converte as listas do banco em Strings formatadas
        String intencoesFormatadas = formatarIntencoes(contexto);
        String usuarioInfoFormatada = formatarUsuarioInfo(contexto);
        String historicoFormatado = formatarHistoricoChat(contexto);

        // 2. Monta o Prompt do Gemini com todo o contexto do usuário
        String promptCompleto = """
                Você é a assistente Longeva. Responda de forma acolhedora.
                
                Informações do Usuário:
                - Nome: %s
                - Gostos/Hobbies: 
                %s
                
                Últimas intenções identificadas:
                %s
                
                Histórico recente do chat:
                %s
                
                Mensagem atual do usuário: %s
                """.formatted(
                usuario.getNome(),
                usuarioInfoFormatada,
                intencoesFormatadas,
                historicoFormatado,
                mensagemAtual
        );

        // 3. Envia o prompt formatado para a API do Gemini
        return enviarParaGeminiApi(promptCompleto);
    }

    // --- MÉTODOS AUXILIARES DE FORMATAÇÃO ---

    private String formatarIntencoes(Contexto contexto) {
        if (contexto == null || contexto.getIntencoes() == null || contexto.getIntencoes().isEmpty()) {
            return "- Nenhuma intenção recente registrada.";
        }
        return "- " + String.join("\n- ", contexto.getIntencoes());
    }

    private String formatarUsuarioInfo(Contexto contexto) {
        if (contexto == null || contexto.getUsuarioInfo() == null || contexto.getUsuarioInfo().isEmpty()) {
            return "- Nenhuma informação extra sobre o usuário.";
        }
        return "- " + String.join("\n- ", contexto.getUsuarioInfo());
    }

    private String formatarHistoricoChat(Contexto contexto) {
        if (contexto == null || contexto.getChat() == null || contexto.getChat().isEmpty()) {
            return "Sem histórico prévio.";
        }
        return String.join("\n", contexto.getChat());
    }

    private String enviarParaGeminiApi(String prompt) {
        return googleAiConfig.googleGenaiModel()
                .call(
                        new Prompt(prompt).getUserMessage());
    }
}
