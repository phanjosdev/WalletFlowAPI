package com.example.demo.Repository;
import com.example.demo.Model.Despesa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface despesarepository extends JpaRepository<Despesa,Integer> {
    
}