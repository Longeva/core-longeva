package com.example.projeto_longeva.domain.contexto.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "contexto")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Contexto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "intencoes", columnDefinition = "json")
    private List<String> intencoes = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "usuario_info", columnDefinition = "json")
    private List<String> usuarioInfo = new ArrayList<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "chat", columnDefinition = "json")
    private List<String> chat = new ArrayList<>();

    public void addIntencao(String intencao) {
        if (intencao != null && !intencao.isBlank()) {
            this.intencoes.add(intencao);
            if (this.intencoes.size() > 10) {
                this.intencoes.removeFirst(); // Mantém no máximo 10 itens (FIFO)
            }
        }
    }

    public void addUsuarioInfo(String info) {
        if (info != null && !info.isBlank()) {
            this.usuarioInfo.add(info);
            if (this.usuarioInfo.size() > 10) {
                this.usuarioInfo.removeFirst(); // Mantém no máximo 10 itens (FIFO)
            }
        }
    }

    public void addMensagemChat(String mensagem) {
        if (mensagem != null && !mensagem.isBlank()) {
            this.chat.add(mensagem);
            if (this.chat.size() > 5) {
                this.chat.removeFirst();
            }
        }
    }
}