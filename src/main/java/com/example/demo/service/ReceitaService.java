
package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.demo.dto.ReceitaRequest;
import com.example.demo.dto.ReceitaResponse;
import com.example.demo.enums.TipoCategoria;
import com.example.demo.model.Categoria;
import com.example.demo.model.Receita;
import com.example.demo.model.Usuario;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.ReceitaRepository;
import com.example.demo.repository.UsuarioRepository;

@Service
public class ReceitaService {

    private final ReceitaRepository receitaRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public ReceitaService(
            ReceitaRepository receitaRepository,
            CategoriaRepository categoriaRepository,
            UsuarioRepository usuarioRepository) {
        this.receitaRepository = receitaRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private Integer obterUsuarioId() {
        Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

        return (Integer) authentication.getPrincipal();
    }

    public ReceitaResponse criarReceita(ReceitaRequest request) {

        Integer usuarioId = obterUsuarioId();

        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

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
        receita.setUsuario(usuario);

        Receita receitaSalva = receitaRepository.save(receita);

        return converterParaResponse(receitaSalva);
    }

    public List<ReceitaResponse> listarReceitas() {

        Integer usuarioId = obterUsuarioId();

        List<Receita> receitas =
            receitaRepository.findAllByUsuario_IdUsuario(usuarioId);

        List<ReceitaResponse> responses = new ArrayList<>();

        for (int i = 0; i < receitas.size(); i++) {
            Receita receita = receitas.get(i);
            ReceitaResponse response = converterParaResponse(receita);
            responses.add(response);
        }

        return responses;
    }

    public ReceitaResponse buscarReceitaPorId(Integer idReceita) {

        Integer usuarioId = obterUsuarioId();

        Receita receita = receitaRepository
            .findByIdReceitaAndUsuario_IdUsuario(idReceita, usuarioId)
            .orElseThrow(() -> new RuntimeException("Receita não encontrada"));

        return converterParaResponse(receita);
    }

    public ReceitaResponse atualizarReceita(
            Integer idReceita,
            ReceitaRequest request) {

        Integer usuarioId = obterUsuarioId();

        Receita receita = receitaRepository
            .findByIdReceitaAndUsuario_IdUsuario(idReceita, usuarioId)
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

        Integer usuarioId = obterUsuarioId();

        Receita receita = receitaRepository
            .findByIdReceitaAndUsuario_IdUsuario(idReceita, usuarioId)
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
