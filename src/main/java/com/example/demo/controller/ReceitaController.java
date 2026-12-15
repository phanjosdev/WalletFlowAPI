
package com.example.demo.controller;

import com.example.demo.dto.ReceitaResponse;
import com.example.demo.dto.ReceitaRequest;
import com.example.demo.service.ReceitaService;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/api/walletflow/receitas")
public class ReceitaController {

    private final ReceitaService receitaService;

    public ReceitaController(ReceitaService receitaService) {
        this.receitaService = receitaService;
    }

    @PostMapping
    public ReceitaResponse criarReceita(@Valid @RequestBody ReceitaRequest request) {
        return receitaService.criarReceita(request);
    }

    @GetMapping
    public List<ReceitaResponse> listarReceita() {
        return receitaService.listarReceitas();
    }

    @PutMapping("/{id}")
    public ReceitaResponse atualizarReceita(
            @PathVariable Integer id,
            @Valid @RequestBody ReceitaRequest request) {

        return receitaService.atualizarReceita(id, request);
    }

    @DeleteMapping("/{id}")
    public void excluirReceita(@PathVariable Integer id) {
        receitaService.excluirReceita(id);
    }
}
