package com.example.projeto_longeva.domain.contexto.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "contexto")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Contexto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String contextoGeral;

    private String chat;
}