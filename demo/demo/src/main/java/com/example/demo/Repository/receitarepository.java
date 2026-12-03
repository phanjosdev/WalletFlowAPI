package com.example.demo.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.demo.Model.Receita;

public interface receitarepository extends JpaRepository<Receita,Integer> {
    
}