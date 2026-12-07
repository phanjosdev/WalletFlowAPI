package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Receita;

public interface ReceitaRepository extends JpaRepository<Receita, Integer> {
}
