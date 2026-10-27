package com.example.projeto_longeva.channel.telegram.service;

import com.example.projeto_longeva.domain.contexto.repository.ContextoRepository;
import com.example.projeto_longeva.domain.contexto.service.ContextoService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import com.example.projeto_longeva.channel.IncomingMessage;
import com.example.projeto_longeva.channel.MessagingChannel;
import com.example.projeto_longeva.domain.usuario.model.EtapaCadastro;
import com.example.projeto_longeva.domain.usuario.model.Usuario;
import com.example.projeto_longeva.domain.usuario.service.UsuarioService;
import com.example.projeto_longeva.ai.service.GoogleAiService;

@Service
@AllArgsConstructor
public class TelegramService {

    private final UsuarioService usuarioService;
    private final MessagingChannel messagingChannel;
    private final GoogleAiService googleAiService;
    private final ContextoService contextoService;

    public void handle(IncomingMessage incomingMessage) {
        String chatId = incomingMessage.chatId();
        String texto = incomingMessage.text();

        // 1. Interpeta o /start antes de qualquer outra verificação
        if ("/start".equalsIgnoreCase(texto.trim())) {
            reiniciarOuIniciarCadastro(chatId);
            return;
        }

        var usuarioExistente = usuarioService.buscarPorChatId(chatId);

        // Se o utilizador mandar mensagem sem ter executado o /start
        if (usuarioExistente.isEmpty()) {
            reiniciarOuIniciarCadastro(chatId);
            return;
        }

        var usuario = usuarioExistente.get();

        // 2. Processa as etapas normais do cadastro
        switch (usuario.getEtapaCadastro()) {
            case AGUARDANDO_NOME -> {
                usuario.setNome(texto);

                usuario.setEtapaCadastro(EtapaCadastro.AGUARDANDO_TELEFONE);
                usuarioService.atualizar(usuario);
                messagingChannel.sendText(chatId, "Prazer, " + usuario.getNome() + "! Agora diga-me o seu telefone.");
            }
            case AGUARDANDO_TELEFONE -> {
                usuario.setTelefone(texto);
                usuario.setEtapaCadastro(EtapaCadastro.CONCLUIDO);
                usuarioService.atualizar(usuario);
                messagingChannel.sendText(chatId, "Cadastro concluído! Já pode conversar comigo à vontade.");
            }
            case CONCLUIDO -> messagingChannel.sendText(chatId,
                    googleAiService.chatGoogleGenai(texto));
        }
    }

    private void reiniciarOuIniciarCadastro(String chatId) {
        var usuario = usuarioService.buscarPorChatId(chatId)
                .orElseGet(Usuario::new);

        usuario.setChatId(chatId);
        usuario.setNome(null);
        usuario.setTelefone(null);
        usuario.setEtapaCadastro(EtapaCadastro.AGUARDANDO_NOME);

        usuarioService.atualizar(usuario);
        messagingChannel.sendText(chatId, "Olá! Eu sou o assistente Longeva. Qual é o seu nome?");
    }
}