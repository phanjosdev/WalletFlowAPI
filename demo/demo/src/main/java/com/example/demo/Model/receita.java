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
public class receita {
    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private int id_receita;

    @Column(nullable = false, unique=true)
    private String nome_receita;

    @Column(nullable = false, unique=true)
    private int valor_receita;
    
    @Column(nullable = false, unique = true)
    private LocalDateTime data_receita;

    @Column(nullable = true)
    private String observacao_receita;

    //GETTERS
    public int GetIdReceita(){
        return id_receita;
    }

    public String GetNameReceita(){
        return nome_receita;
    }

    public int GetValorReceita(){
        return valor_receita;
    }

    public LocalDateTime GetDataReceita(){
        return data_receita;
    }

    public String GetObservaçãoReceita(){
        return observacao_receita;
    }

    //SETTERS
    public void SetIdDespesa(int id_receita){
        this.id_receita=id_receita;
    }

    public void SetNomeDespesa(String nome_receita){
        this.nome_receita=nome_receita;
    }

    public void SetValorDespesa(int valor_receita){
        this.valor_receita=valor_receita;
    }

    public void SetDataDespesa(LocalDateTime data_receita){
        this.data_receita=data_receita;
    }

    public void SetObservacaoDespesa(String observacao_receita){
        this.observacao_receita = observacao_receita;
    }

}
