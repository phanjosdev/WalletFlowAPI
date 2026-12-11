package com.example.demo.dto;

import java.math.BigDecimal;

public record OrcamentoResponse(
    Integer id,
    BigDecimal valorLimite,
    Integer mesReferencia,
    Integer anoReferencia,
    Integer categoriaId,
    String categoriaNome
) {}
