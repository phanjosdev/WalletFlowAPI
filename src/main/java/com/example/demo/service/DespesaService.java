
package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.DespesaRequest;
import com.example.demo.dto.DespesaResponse;
import com.example.demo.enums.TipoCategoria;
import com.example.demo.model.Categoria;
import com.example.demo.model.Despesa;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.DespesaRepository;

@Service
public class DespesaService {

    private final DespesaRepository despesaRepository;
    private final CategoriaRepository categoriaRepository;

    public DespesaService(
            DespesaRepository despesaRepository,
            CategoriaRepository categoriaRepository) {
        this.despesaRepository = despesaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public DespesaResponse criarDespesa(DespesaRequest request) {

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
            .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));

        if (categoria.getTipoCategoria() != TipoCategoria.DESPESA) {
            throw new RuntimeException("Categoria incompatível");
        }

        Despesa despesa = new Despesa();
        despesa.setNome(request.getNome());
        despesa.setValor(request.getValor());
        despesa.setData(request.getData());
        despesa.setObservacao(request.getObservacao());
        despesa.setCategoria(categoria);
        // despesa.setUsuario(usuario);

        Despesa despesaSalva = despesaRepository.save(despesa);

        DespesaResponse response = new DespesaResponse(
            despesaSalva.getIdDespesa(),
            despesaSalva.getNome(),
            despesaSalva.getValor(),
            despesaSalva.getData(),
            despesaSalva.getObservacao(),
            despesaSalva.getCategoria().getIdCategoria(),
            despesaSalva.getCategoria().getNomeCategoria()
        );

        return response;
    }

    public List<DespesaResponse> listarDespesas() {

        List<Despesa> despesas = despesaRepository.findAll();
        List<DespesaResponse> responses = new ArrayList<>();

        for (int i = 0; i < despesas.size(); i++) {

            Despesa despesa = despesas.get(i);

            DespesaResponse response = new DespesaResponse(
                despesa.getIdDespesa(),
                despesa.getNome(),
                despesa.getValor(),
                despesa.getData(),
                despesa.getObservacao(),
                despesa.getCategoria().getIdCategoria(),
                despesa.getCategoria().getNomeCategoria()
            );

            responses.add(response);
        }

        return responses;
    }

    public DespesaResponse buscarDespesaPorId(Integer idDespesa) {

        Despesa despesa = despesaRepository.findById(idDespesa)
            .orElseThrow(() -> new RuntimeException("Despesa não encontrada"));

        DespesaResponse response = new DespesaResponse(
            despesa.getIdDespesa(),
            despesa.getNome(),
            despesa.getValor(),
            despesa.getData(),
            despesa.getObservacao(),
            despesa.getCategoria().getIdCategoria(),
            despesa.getCategoria().getNomeCategoria()
        );

        return response;
    }

    public DespesaResponse atualizarDespesa(
            Integer idDespesa,
            DespesaRequest request) {

        Despesa despesa = despesaRepository.findById(idDespesa)
            .orElseThrow(() -> new RuntimeException("Despesa não encontrada"));

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
            .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));

        if (categoria.getTipoCategoria() != TipoCategoria.DESPESA) {
            throw new RuntimeException("Categoria incompatível");
        }

        despesa.setCategoria(categoria);
        despesa.setNome(request.getNome());
        despesa.setValor(request.getValor());
        despesa.setData(request.getData());
        despesa.setObservacao(request.getObservacao());

        Despesa despesaSalva = despesaRepository.save(despesa);

        DespesaResponse response = new DespesaResponse(
            despesaSalva.getIdDespesa(),
            despesaSalva.getNome(),
            despesaSalva.getValor(),
            despesaSalva.getData(),
            despesaSalva.getObservacao(),
            despesaSalva.getCategoria().getIdCategoria(),
            despesaSalva.getCategoria().getNomeCategoria()
        );

        return response;
    }

    public void excluirDespesa(Integer idDespesa) {

        Despesa despesa = despesaRepository.findById(idDespesa)
            .orElseThrow(() -> new RuntimeException("Despesa não encontrada"));

        despesaRepository.delete(despesa);
    }
}
