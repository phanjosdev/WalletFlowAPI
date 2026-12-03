package com.example.demo.DTO;

import java.time.LocalDateTime;

public record receitaResponse(
    int id_receita,
    String nome,
    int valor,
    LocalDateTime Data,
    String observacao,
    Long categoria_id 
) {}
