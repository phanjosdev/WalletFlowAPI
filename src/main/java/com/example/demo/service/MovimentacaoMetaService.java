
package com.example.demo.service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.dto.MovimentacaoMetaRequest;
import com.example.demo.dto.MovimentacaoMetaResponse;
import com.example.demo.enums.TipoMovimentacaoMeta;
import com.example.demo.model.MetaFinanceira;
import com.example.demo.model.MovimentacaoMeta;
import com.example.demo.repository.MetaFinanceiraRepository;
import com.example.demo.repository.MovimentacaoMetaRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MovimentacaoMetaService {

    private final MovimentacaoMetaRepository movimentacaoMetaRepository;
    private final MetaFinanceiraRepository metaFinanceiraRepository;

    public MovimentacaoMetaService(
            MovimentacaoMetaRepository movimentacaoMetaRepository,
            MetaFinanceiraRepository metaFinanceiraRepository) {
        this.movimentacaoMetaRepository = movimentacaoMetaRepository;
        this.metaFinanceiraRepository = metaFinanceiraRepository;
    }

    private Integer obterUsuarioId() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return (Integer) authentication.getPrincipal();
    }

    @Transactional
    public MovimentacaoMetaResponse criarMovimentacao(
            Integer idMeta,
            MovimentacaoMetaRequest request) {

        Integer usuarioId = obterUsuarioId();

        MetaFinanceira meta = metaFinanceiraRepository
        .buscarMetaComBloqueio(idMeta, usuarioId)
        .orElseThrow(() -> new RuntimeException("Meta não encontrada."));

        BigDecimal saldoAtual = calcularSaldo(meta);

        if (request.getTipoMovimentacao() == TipoMovimentacaoMeta.RETIRADA
                && request.getValor().compareTo(saldoAtual) > 0) {
            throw new RuntimeException("Saldo insuficiente para realizar essa retirada.");
        }

        MovimentacaoMeta movimentacao = new MovimentacaoMeta();

        movimentacao.setValor(request.getValor());
        movimentacao.setData(request.getData());
        movimentacao.setTipoMovimentacao(request.getTipoMovimentacao());
        movimentacao.setMetaFinanceira(meta);

        MovimentacaoMeta movimentacaoSalva =
                movimentacaoMetaRepository.save(movimentacao);

        return converterParaResponse(movimentacaoSalva);
    }

    public List<MovimentacaoMetaResponse> listarPorMeta(Integer idMeta) {
        Integer usuarioId = obterUsuarioId();

        MetaFinanceira meta = metaFinanceiraRepository
                .findByIdMetaAndUsuario_IdUsuario(idMeta, usuarioId)
                .orElseThrow(() -> new RuntimeException("Meta não encontrada."));

        return movimentacaoMetaRepository.findByMetaFinanceira(meta)
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    public MovimentacaoMetaResponse buscarPorId(Integer id) {
        Integer usuarioId = obterUsuarioId();

        MovimentacaoMeta movimentacao = movimentacaoMetaRepository
                .findByIdMovimentacaoAndMetaFinanceira_Usuario_IdUsuario(id, usuarioId)
                .orElseThrow(() -> new RuntimeException("Movimentação não encontrada."));

        return converterParaResponse(movimentacao);
    }

    public void excluirMovimentacao(Integer id) {
        Integer usuarioId = obterUsuarioId();

        MovimentacaoMeta movimentacao = movimentacaoMetaRepository
                .findByIdMovimentacaoAndMetaFinanceira_Usuario_IdUsuario(id, usuarioId)
                .orElseThrow(() -> new RuntimeException("Movimentação não encontrada."));

        movimentacaoMetaRepository.delete(movimentacao);
    }

    private BigDecimal calcularSaldo(MetaFinanceira meta) {
        List<MovimentacaoMeta> movimentacoes =
                movimentacaoMetaRepository.findByMetaFinanceira(meta);

        BigDecimal adicoes = movimentacoes.stream()
                .filter(m -> m.getTipoMovimentacao() == TipoMovimentacaoMeta.ADICAO)
                .map(MovimentacaoMeta::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal retiradas = movimentacoes.stream()
                .filter(m -> m.getTipoMovimentacao() == TipoMovimentacaoMeta.RETIRADA)
                .map(MovimentacaoMeta::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return adicoes.subtract(retiradas);
    }

    private MovimentacaoMetaResponse converterParaResponse(
            MovimentacaoMeta movimentacao) {

        return new MovimentacaoMetaResponse(
                movimentacao.getIdMovimentacao(),
                movimentacao.getValor(),
                movimentacao.getData(),
                movimentacao.getTipoMovimentacao(),
                movimentacao.getMetaFinanceira().getIdMeta()
        );
    }
}
