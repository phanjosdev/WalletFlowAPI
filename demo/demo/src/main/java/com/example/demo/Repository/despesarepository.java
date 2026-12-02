package com.example.demo.Repository;
import com.example.demo.Model.despesa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface despesarepository extends JpaRepository<despesa,Integer> {
    
}