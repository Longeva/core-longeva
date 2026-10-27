package com.example.projeto_longeva.domain.contexto.repository;

import com.example.projeto_longeva.domain.contexto.model.Contexto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContextoRepository extends JpaRepository<Contexto, Long> {
    String findById(String id);
}
