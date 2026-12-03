package com.example.demo.Repository;
import com.example.demo.Model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface Usuariorepository extends JpaRepository<Usuario,Integer> {

}