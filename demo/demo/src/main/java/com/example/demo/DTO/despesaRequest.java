package com.example.demo.DTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

public class DespesaRequest {
    @NotBlank @Size(min = 2, max = 100) String nome;
    @NotNull @Positive int valor;
    @NotNull @PastOrPresent LocalDateTime Data;
    @Size(max = 500) String observacao;
    @NotNull @Positive Long categoria_id;
}
