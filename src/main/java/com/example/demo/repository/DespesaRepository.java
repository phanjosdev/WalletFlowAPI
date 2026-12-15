
package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Despesa;

public interface DespesaRepository extends JpaRepository<Despesa, Integer> {

    List<Despesa> findAllByUsuario_IdUsuario(Integer usuarioId);

    Optional<Despesa> findByIdDespesaAndUsuario_IdUsuario(
        Integer idDespesa,
        Integer usuarioId
    );
}
