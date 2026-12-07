package com.example.demo.dto;

import java.time.LocalDate;

public record UsuarioResponse(
    Integer id,
    String nome,
    String email,
    LocalDate dataNascimento
) {}
