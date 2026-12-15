package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Receita;

public interface ReceitaRepository extends JpaRepository<Receita, Integer> {

    List<Receita> findAllByUsuario_IdUsuario(Integer usuarioId);

    Optional<Receita> findByIdReceitaAndUsuario_IdUsuario(
        Integer idReceita,
        Integer usuarioId
    );
}
