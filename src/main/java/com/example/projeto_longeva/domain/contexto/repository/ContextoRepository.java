package com.example.projeto_longeva.domain.contexto.repository;

import com.example.projeto_longeva.domain.contexto.model.Contexto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContextoRepository extends JpaRepository<Contexto, Long> {

}
