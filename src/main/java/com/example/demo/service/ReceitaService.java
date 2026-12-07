
package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.ReceitaRequest;
import com.example.demo.dto.ReceitaResponse;
import com.example.demo.enums.TipoCategoria;
import com.example.demo.model.Categoria;
import com.example.demo.model.Receita;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.ReceitaRepository;

@Service
public class ReceitaService {

    private final ReceitaRepository receitaRepository;
    private final CategoriaRepository categoriaRepository;

    public ReceitaService(
            ReceitaRepository receitaRepository,
            CategoriaRepository categoriaRepository) {
        this.receitaRepository = receitaRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public ReceitaResponse criarReceita(ReceitaRequest request) {

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
            .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));

        if (categoria.getTipoCategoria() != TipoCategoria.RECEITA) {
            throw new RuntimeException("Categoria incompatível");
        }

        Receita receita = new Receita();
        receita.setNome(request.getNome());
        receita.setValor(request.getValor());
        receita.setData(request.getData());
        receita.setObservacao(request.getObservacao());
        receita.setCategoria(categoria);

        // A associação com o usuário será implementada com a autenticação.
        // receita.setUsuario(usuario);

        Receita receitaSalva = receitaRepository.save(receita);

        return converterParaResponse(receitaSalva);
    }

    public List<ReceitaResponse> listarReceitas() {

        List<Receita> receitas = receitaRepository.findAll();
        List<ReceitaResponse> responses = new ArrayList<>();

        for (int i = 0; i < receitas.size(); i++) {
            Receita receita = receitas.get(i);
            ReceitaResponse response = converterParaResponse(receita);
            responses.add(response);
        }

        return responses;
    }

    public ReceitaResponse buscarReceitaPorId(Integer idReceita) {

        Receita receita = receitaRepository.findById(idReceita)
            .orElseThrow(() -> new RuntimeException("Receita não encontrada"));

        return converterParaResponse(receita);
    }

    public ReceitaResponse atualizarReceita(
            Integer idReceita,
            ReceitaRequest request) {

        Receita receita = receitaRepository.findById(idReceita)
            .orElseThrow(() -> new RuntimeException("Receita não encontrada"));

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
            .orElseThrow(() -> new RuntimeException("Categoria não encontrada"));

        if (categoria.getTipoCategoria() != TipoCategoria.RECEITA) {
            throw new RuntimeException("Categoria incompatível");
        }

        receita.setNome(request.getNome());
        receita.setValor(request.getValor());
        receita.setData(request.getData());
        receita.setObservacao(request.getObservacao());
        receita.setCategoria(categoria);

        Receita receitaSalva = receitaRepository.save(receita);

        return converterParaResponse(receitaSalva);
    }

    public void excluirReceita(Integer idReceita) {

        Receita receita = receitaRepository.findById(idReceita)
            .orElseThrow(() -> new RuntimeException("Receita não encontrada"));

        receitaRepository.delete(receita);
    }

    private ReceitaResponse converterParaResponse(Receita receita) {

        return new ReceitaResponse(
            receita.getIdReceita(),
            receita.getNome(),
            receita.getValor(),
            receita.getData(),
            receita.getObservacao(),
            receita.getCategoria().getIdCategoria(),
            receita.getCategoria().getNomeCategoria()
        );
    }
}
