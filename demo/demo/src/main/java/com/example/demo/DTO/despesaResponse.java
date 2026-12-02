package com.example.demo.DTO;

import java.time.LocalDateTime;

public record despesaResponse(
    int id_despesa,
    String nome,
    int valor,
    LocalDateTime Data,
    String observacao,
    Long categoria_id 
) {}
