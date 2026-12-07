package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReceitaResponse(
    Integer id,
    String nome,
    BigDecimal valor,
    LocalDate data,
    String observacao,
    Integer categoriaId,
    String categoriaNome
) {}
