
package com.example.demo.service;

import com.example.demo.dto.OrcamentoRequest;
import com.example.demo.dto.OrcamentoResponse;
import com.example.demo.model.Categoria;
import com.example.demo.model.Orcamento;
import com.example.demo.enums.TipoCategoria;
import com.example.demo.model.Usuario;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.OrcamentoRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrcamentoService {

    private final OrcamentoRepository orcamentoRepository;
    private final CategoriaRepository categoriaRepository;

    public OrcamentoService(
            OrcamentoRepository orcamentoRepository,
            CategoriaRepository categoriaRepository) {
        this.orcamentoRepository = orcamentoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    private Integer obterUsuarioId() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return (Integer) authentication.getPrincipal();
    }

    public OrcamentoResponse criarOrcamento(OrcamentoRequest request, Usuario usuario) {
        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada."));

        if (categoria.getTipoCategoria() != TipoCategoria.DESPESA) {
            throw new RuntimeException("O orçamento deve utilizar uma categoria de despesa.");
        }

        Orcamento orcamento = new Orcamento();

        orcamento.setValorLimite(request.getValorLimite());
        orcamento.setMesReferencia(request.getMesReferencia());
        orcamento.setAnoReferencia(request.getAnoReferencia());
        orcamento.setCategoria(categoria);
        orcamento.setUsuario(usuario);

        Orcamento orcamentoSalvo = orcamentoRepository.save(orcamento);

        return converterParaResponse(orcamentoSalvo);
    }

    public List<OrcamentoResponse> listarOrcamentos() {
        Integer usuarioId = obterUsuarioId();

        return orcamentoRepository.findAllByUsuario_IdUsuario(usuarioId)
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    public OrcamentoResponse buscarPorId(Integer id) {
        Integer usuarioId = obterUsuarioId();

        Orcamento orcamento = orcamentoRepository
                .findByIdOrcamentoAndUsuario_IdUsuario(id, usuarioId)
                .orElseThrow(() -> new RuntimeException("Orçamento não encontrado."));

        return converterParaResponse(orcamento);
    }

    public OrcamentoResponse atualizarOrcamento(
            Integer id,
            OrcamentoRequest request) {

        Integer usuarioId = obterUsuarioId();

        Orcamento orcamento = orcamentoRepository
                .findByIdOrcamentoAndUsuario_IdUsuario(id, usuarioId)
                .orElseThrow(() -> new RuntimeException("Orçamento não encontrado."));

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new RuntimeException("Categoria não encontrada."));

        if (categoria.getTipoCategoria() != TipoCategoria.DESPESA) {
            throw new RuntimeException("O orçamento deve utilizar uma categoria de despesa.");
        }

        orcamento.setValorLimite(request.getValorLimite());
        orcamento.setMesReferencia(request.getMesReferencia());
        orcamento.setAnoReferencia(request.getAnoReferencia());
        orcamento.setCategoria(categoria);

        Orcamento orcamentoAtualizado = orcamentoRepository.save(orcamento);

        return converterParaResponse(orcamentoAtualizado);
    }

    public void excluirOrcamento(Integer id) {
        Integer usuarioId = obterUsuarioId();

        Orcamento orcamento = orcamentoRepository
                .findByIdOrcamentoAndUsuario_IdUsuario(id, usuarioId)
                .orElseThrow(() -> new RuntimeException("Orçamento não encontrado."));

        orcamentoRepository.delete(orcamento);
    }

    private OrcamentoResponse converterParaResponse(Orcamento orcamento) {
        return new OrcamentoResponse(
                orcamento.getIdOrcamento(),
                orcamento.getValorLimite(),
                orcamento.getMesReferencia(),
                orcamento.getAnoReferencia(),
                orcamento.getCategoria().getIdCategoria(),
                orcamento.getCategoria().getNomeCategoria()
        );
    }
}
