
package com.example.demo.controller;

import com.example.demo.dto.DespesaRequest;
import com.example.demo.dto.DespesaResponse;
import com.example.demo.service.DespesaService;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/walletflow/despesas")
public class DespesaController {

    private final DespesaService despesaService;

    public DespesaController(DespesaService despesaService) {
        this.despesaService = despesaService;
    }

    @PostMapping
    public DespesaResponse criarDespesa(
            @Valid @RequestBody DespesaRequest request) {

        return despesaService.criarDespesa(request);
    }

    @GetMapping
    public List<DespesaResponse> listarDespesas() {
        return despesaService.listarDespesas();
    }

    @PutMapping("/{id}")
    public DespesaResponse atualizarDespesa(
            @PathVariable Integer id,
            @Valid @RequestBody DespesaRequest request) {

        return despesaService.atualizarDespesa(id, request);
    }

    @DeleteMapping("/{id}")
    public void excluirDespesa(@PathVariable Integer id) {
        despesaService.excluirDespesa(id);
    }
}
