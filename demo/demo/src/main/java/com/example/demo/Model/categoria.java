package com.example.demo.Model;
import com.example.demo.Enums.TipoCategoria;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table(name = "categorias")
public class categoria {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private int id_categoria;

    @Column(nullable = false)  
    private String nome_categoria;

    @Column(nullable = false) 
    private TipoCategoria tipo_categoria;

   

    //GETTERS
    public int GetIdCategoria(){
        return id_categoria;
    }

    public String GetNomeCategoria(){
        return nome_categoria;
    }

    public TipoCategoria GetTipoCategoria(){
        return tipo_categoria;
    }

    //SETTERS
    public void SetIdCategoria(int id_categoria){
        this.id_categoria=id_categoria;
    }

    public void SetNomeCategoria(String nome_categoria){
        this.nome_categoria = nome_categoria;
    }

    public void SetEmailUsuario(TipoCategoria tipo_categoria){
        this.tipo_categoria = tipo_categoria;
    }

}
