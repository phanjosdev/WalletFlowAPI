package com.example.demo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    boolean existsByEmailUsuario(String emailUsuario);

    boolean existsByEmailUsuarioIgnoreCase(String emailUsuario);

    boolean existsByEmailUsuarioIgnoreCaseAndIdUsuarioNot(
            String emailUsuario,
            Integer idUsuario
    );

    Optional<Usuario> findByEmailUsuario(String emailUsuario);

    Optional<Usuario> findByEmailUsuarioIgnoreCase(String emailUsuario);
}