package com.example.demo.dto;

import com.example.demo.enums.TipoCategoria;

public record CategoriaResponse(
    Integer id,
    String nome,
    TipoCategoria tipo
) {}
