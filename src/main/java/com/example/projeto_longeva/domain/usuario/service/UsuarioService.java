package com.example.projeto_longeva.domain.usuario.service;

import com.example.projeto_longeva.domain.usuario.model.EtapaCadastro;
import com.example.projeto_longeva.domain.usuario.model.Usuario;
import com.example.projeto_longeva.domain.usuario.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public Optional<Usuario> buscarPorChatId(String chatId) {
        return usuarioRepository.findByChatId(chatId);
    }

    public Usuario iniciarCadastro(String chatId) {
        var usuario = new Usuario();
        usuario.setChatId(chatId);
        usuario.setEtapaCadastro(EtapaCadastro.AGUARDANDO_NOME);
        return usuarioRepository.save(usuario);
    }

    public Usuario atualizar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }
}