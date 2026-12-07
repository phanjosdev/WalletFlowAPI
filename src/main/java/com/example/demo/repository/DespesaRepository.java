package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Despesa;

public interface DespesaRepository extends JpaRepository<Despesa, Integer> {
}
