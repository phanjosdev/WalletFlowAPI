package com.example.demo.Model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table(name = "usuario")
public class usuario {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private int id_usuario;

    @Column(nullable = false)  
    private String nome_usuario;

    @Column(nullable = false) 
    private String email_usuario;

    @Column(nullable = false)  
    private String senha_usuario;

    @Column(nullable = false)  
    private LocalDate datanasc_usuario;

    //GETTERS
    public int GetIdUsuario(){
        return id_usuario;
    }

    public String GetNomeUsuario(){
        return nome_usuario;
    }

    public String GetEmailUsuario(){
        return email_usuario;
    }

    public String GetSenhaUsuario(){
        return senha_usuario;
    }

    public LocalDate GetDataNascUsuario(){
        return datanasc_usuario;
    }

    //SETTERS
    public void SetIdUsuario(int id_usuario){
        this.id_usuario=id_usuario;
    }

    public void SetNomeUsuario(String nome_usuario){
        this.nome_usuario = nome_usuario;
    }

    public void SetEmailUsuario(String email_usuario){
        this.email_usuario = email_usuario;
    }

    public void SetSenhaUsuario(String senha_usuario){
        this.senha_usuario = senha_usuario;
    }

    public void SetDataNascUsuario(LocalDate datanasc_usuario){
        this.datanasc_usuario = datanasc_usuario;
    }
}
