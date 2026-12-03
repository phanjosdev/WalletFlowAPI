package com.example.demo.DTO;

import com.example.demo.Enums.TipoCategoria;

public record categoriaResponse(
    Long id_categoria,
    String nome,
    TipoCategoria tipocategoria
) {}
