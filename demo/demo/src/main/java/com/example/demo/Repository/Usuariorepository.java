package com.example.demo.Repository;
import com.example.demo.Model.usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Usuariorepository extends JpaRepository<usuario,Integer> {

}