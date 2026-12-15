
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Orcamento;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Integer> {

    List<Orcamento> findAllByUsuario_IdUsuario(Integer usuarioId);

    Optional<Orcamento> findByIdOrcamentoAndUsuario_IdUsuario(
            Integer idOrcamento,
            Integer usuarioId
    );
}
