package com.example.demo.DTO;

import java.time.LocalDate;

public record usuarioResponse(
    int id_usuario,
    String nome,
    String email,
    String senha,
    LocalDate datanasc
) {}
