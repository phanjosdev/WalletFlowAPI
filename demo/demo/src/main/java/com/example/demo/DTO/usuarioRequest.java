package com.example.demo.DTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

public class usuarioRequest {
    @NotBlank @Size(min = 2, max = 50) String nome;
    @NotBlank @Email @Size(max = 254) String email;
    @NotBlank @Size(min = 8, max = 72) String senha;
    @NotNull @Past LocalDate dataNasci;
}
