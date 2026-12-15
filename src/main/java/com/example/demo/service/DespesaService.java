
package com.example.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.demo.dto.DespesaRequest;
import com.example.demo.dto.DespesaResponse;
import com.example.demo.enums.TipoCategoria;
import com.example.demo.model.Categoria;
import com.example.demo.model.Despesa;
import com.example.demo.model.Usuario;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.DespesaRepository;
import com.example.demo.repository.UsuarioRepository;

@Service
public class DespesaService {

    private final DespesaRepository despesaRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public DespesaService(
            DespesaRepository despesaRepository,
            CategoriaRepository categoriaRepository,
            UsuarioRepository usuarioRepository) {
        this.despesaRepository = despesaRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private Integer obterUsuarioId() {
        Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

        return (Integer) authentication.getPrincipal();
    }

    public DespesaResponse criarDespesa(DespesaRequest request) {

        Integer usuarioId = obterUsuarioId();

        Usuario usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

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
        despesa.setUsuario(usuario);

        Despesa despesaSalva = despesaRepository.save(despesa);

        return converterParaResponse(despesaSalva);
    }

    public List<DespesaResponse> listarDespesas() {

        Integer usuarioId = obterUsuarioId();

        List<Despesa> despesas =
            despesaRepository.findAllByUsuario_IdUsuario(usuarioId);

        List<DespesaResponse> responses = new ArrayList<>();

        for (int i = 0; i < despesas.size(); i++) {
            Despesa despesa = despesas.get(i);
            responses.add(converterParaResponse(despesa));
        }

        return responses;
    }

    public DespesaResponse buscarDespesaPorId(Integer idDespesa) {

        Integer usuarioId = obterUsuarioId();

        Despesa despesa = despesaRepository
            .findByIdDespesaAndUsuario_IdUsuario(idDespesa, usuarioId)
            .orElseThrow(() -> new RuntimeException("Despesa não encontrada"));

        return converterParaResponse(despesa);
    }

    public DespesaResponse atualizarDespesa(
            Integer idDespesa,
            DespesaRequest request) {

        Integer usuarioId = obterUsuarioId();

        Despesa despesa = despesaRepository
            .findByIdDespesaAndUsuario_IdUsuario(idDespesa, usuarioId)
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

        return converterParaResponse(despesaSalva);
    }

    public void excluirDespesa(Integer idDespesa) {

        Integer usuarioId = obterUsuarioId();

        Despesa despesa = despesaRepository
            .findByIdDespesaAndUsuario_IdUsuario(idDespesa, usuarioId)
            .orElseThrow(() -> new RuntimeException("Despesa não encontrada"));

        despesaRepository.delete(despesa);
    }

    private DespesaResponse converterParaResponse(Despesa despesa) {

        return new DespesaResponse(
            despesa.getIdDespesa(),
            despesa.getNome(),
            despesa.getValor(),
            despesa.getData(),
            despesa.getObservacao(),
            despesa.getCategoria().getIdCategoria(),
            despesa.getCategoria().getNomeCategoria()
        );
    }
}
