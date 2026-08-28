package com.example.projeto_longeva.Telegram.Services;

import org.springframework.stereotype.Service;

import com.example.projeto_longeva.Messaging.IncomingMessage;
import com.example.projeto_longeva.Messaging.MessagingChannel;
import com.example.projeto_longeva.Usuario.Model.EtapaCadastro;
import com.example.projeto_longeva.Usuario.Model.Usuario;
import com.example.projeto_longeva.Usuario.Repository.UsuarioRepository;
import com.example.projeto_longeva.WebAI.Services.GoogleAiServices;

@Service
public class TelegramServices {

    private final UsuarioRepository usuarioRepository;
    private final MessagingChannel messagingChannel;
    private final GoogleAiServices googleAiServices;

    public TelegramServices(UsuarioRepository usuarioRepository, MessagingChannel messagingChannel,
            GoogleAiServices googleAiServices) {
        this.usuarioRepository = usuarioRepository;
        this.messagingChannel = messagingChannel;
        this.googleAiServices = googleAiServices;
    }

    public void handle(IncomingMessage incomingMessage) {
        var usuarioExistente = usuarioRepository.findByChatId(incomingMessage.chatId());

        if (usuarioExistente.isEmpty()) {
            criarUsuarioEApresentar(incomingMessage.chatId());
            return;
        }

        var usuario = usuarioExistente.get();

        switch (usuario.getEtapaCadastro()) {
            case AGUARDANDO_NOME -> {
                usuario.setNome(incomingMessage.text());
                usuario.setEtapaCadastro(EtapaCadastro.AGUARDANDO_TELEFONE);
                usuarioRepository.save(usuario);
                messagingChannel.sendText(incomingMessage.chatId(),
                        "Prazer, " + usuario.getNome() + "! Agora me diga seu telefone.");
            }
            case AGUARDANDO_TELEFONE -> {
                usuario.setTelefone(incomingMessage.text());
                usuario.setEtapaCadastro(EtapaCadastro.CONCLUIDO);
                usuarioRepository.save(usuario);
                messagingChannel.sendText(incomingMessage.chatId(),
                        "Cadastro concluído! Já pode conversar comigo à vontade.");
            }
            case CONCLUIDO -> messagingChannel.sendText(incomingMessage.chatId(),
                    googleAiServices.chatGoogleGenai(incomingMessage.text()));
        }
    }

    private void criarUsuarioEApresentar(String chatId) {
        var usuario = new Usuario();
        usuario.setChatId(chatId);
        usuario.setEtapaCadastro(EtapaCadastro.AGUARDANDO_NOME);
        usuarioRepository.save(usuario);
        messagingChannel.sendText(chatId, "Olá! Eu sou o assistente Longeva. Qual é o seu nome?");
    }
}
