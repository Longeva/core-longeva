package com.example.projeto_longeva.domain.contexto.service;

import com.example.projeto_longeva.ai.service.LocalAIService;
import com.example.projeto_longeva.domain.contexto.model.Contexto;
import com.example.projeto_longeva.domain.contexto.repository.ContextoRepository;
import com.example.projeto_longeva.domain.usuario.model.Usuario;
import com.example.projeto_longeva.domain.usuario.repository.UsuarioRepository;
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
    private final UsuarioRepository usuarioRepository;

    public void guardarContextoGeral(String chatId, String message) {
        try {
            // 1. Transforma a String JSON em JsonNode
            JsonNode jsonNode = objectMapper.readTree(message);

            // 2. Busca o Usuário para pegar o Contexto associado
            Usuario usuario = usuarioRepository.findByChatId(chatId)
                    .orElseThrow(() -> new RuntimeException("Chat não encontrado: " + chatId));

            Contexto contexto = usuario.getContexto();

            // 3. Extrai as Strings do JSON e insere nas listas correspondentes
            if (jsonNode.has("intencao")) {
                String intencao = jsonNode.get("intencao").asText();
                contexto.addIntencao(intencao);
            }

            if (jsonNode.has("usuario_info")) {
                String usuarioInfo = jsonNode.get("usuario_info").asText();
                contexto.addUsuarioInfo(usuarioInfo);
            }

            // 4. Atualiza a tabela 'contexto' no MySQL
            contextoRepository.save(contexto);

        } catch (Exception e) {
            System.err.println("Erro ao salvar no banco: " + e.getMessage());
        }
    }

    public void guardarMensagens(String chatId, String mensagemUsuario, String mensagemIA) {
        try {
            Usuario usuario = usuarioRepository.findByChatId(chatId)
                    .orElseThrow(() -> new RuntimeException("Usuário não encontrado com chatId: " + chatId));

            Contexto contexto = usuario.getContexto();
            if (contexto == null) {
                contexto = new Contexto();
                contexto = contextoRepository.save(contexto);
                usuario.setContexto(contexto);
                usuarioRepository.save(usuario);
            }

            contexto.addMensagemChat("User: " + mensagemUsuario);
            contexto.addMensagemChat("Assistant: " + mensagemIA);

            contextoRepository.save(contexto);

        } catch (Exception e) {
            System.err.println("Erro ao guardar histórico de mensagens: " + e.getMessage());
        }
    }
}

