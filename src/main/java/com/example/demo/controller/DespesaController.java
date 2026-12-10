package com.example.demo.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.DespesaRequest;
import com.example.demo.service.DespesaService;

@RestController
@RequestMapping("/api/walletflow/despesas")
public class DespesaController {

    private final DespesaService despesaService;

    public DespesaController(DespesaService despesaService) {
        this.despesaService = despesaService;
    }

    @PostMapping
    public DespesaResponse criarDespesa(@RequestBody DespesaRequest request){
        return despesaService.criarDespesa(request);
    }

}
