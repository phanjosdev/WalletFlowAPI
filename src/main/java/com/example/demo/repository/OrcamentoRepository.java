package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.model.Orcamento;

public interface OrcamentoRepository extends JpaRepository<Orcamento, Integer> {
}
