package com.example.demo.Model;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity 
@Table(name = "despesa")
public class despesa {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private int id_despesa;

    @Column(nullable = false, unique=true)
    private String nome_despesa;

    @Column(nullable = false, unique=true)
    private int valor_despesa;
    
    @Column(nullable = false, unique = true)
    private LocalDateTime data_despesa;

    //GETTERS
    public int GetIdDespesa(){
        return id_despesa;
    }

    public String GetNameDespesa(){
        return nome_despesa;
    }

    public int GetValorDespesa(){
        return valor_despesa;
    }

    public LocalDateTime GetDataDespesa(){
        return data_despesa;
    }

    //SETTERS
    public void SetIdDespesa(int Id){
        this.id_despesa=Id;
    }

    public void SetNomeDespesa(String nome_despesa){
        this.nome_despesa=nome_despesa;
    }

    public void SetValorDespesa(int valor_despesa){
        this.valor_despesa=valor_despesa;
    }

    public void SetDataDespesa(LocalDateTime data_despesa){
        this.data_despesa=data_despesa;
    }

}
