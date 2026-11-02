package com.example.projeto_longeva.domain.usuario.model;

import com.example.projeto_longeva.domain.contexto.model.Contexto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String chatId;

    private String nome;

    private String telefone;

    @Enumerated(EnumType.STRING)
    private EtapaCadastro etapaCadastro;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "contexto_id")
    private Contexto contexto;
}
