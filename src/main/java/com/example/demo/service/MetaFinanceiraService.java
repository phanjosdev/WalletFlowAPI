
package com.example.demo.service;

import com.example.demo.dto.MetaFinanceiraRequest;
import com.example.demo.dto.MetaFinanceiraResponse;
import com.example.demo.enums.TipoMovimentacaoMeta;
import com.example.demo.model.MetaFinanceira;
import com.example.demo.model.MovimentacaoMeta;
import com.example.demo.model.Usuario;
import com.example.demo.repository.MetaFinanceiraRepository;
import com.example.demo.repository.MovimentacaoMetaRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MetaFinanceiraService {

    private final MetaFinanceiraRepository metaFinanceiraRepository;
    private final MovimentacaoMetaRepository movimentacaoMetaRepository;

    public MetaFinanceiraService(
            MetaFinanceiraRepository metaFinanceiraRepository,
            MovimentacaoMetaRepository movimentacaoMetaRepository) {

        this.metaFinanceiraRepository = metaFinanceiraRepository;
        this.movimentacaoMetaRepository = movimentacaoMetaRepository;
    }

    private Integer obterUsuarioId() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return (Integer) authentication.getPrincipal();
    }

    public MetaFinanceiraResponse criarMeta(
            MetaFinanceiraRequest request, Usuario usuario) {

        MetaFinanceira meta = new MetaFinanceira();

        meta.setNomeMeta(request.getNomeMeta());
        meta.setValorObjetivo(request.getValorObjetivo());
        meta.setDataLimite(request.getDataLimite());
        meta.setUsuario(usuario);

        MetaFinanceira metaSalva = metaFinanceiraRepository.save(meta);

        return converterParaResponse(metaSalva);
    }

    public List<MetaFinanceiraResponse> listarMetas() {
        Integer usuarioId = obterUsuarioId();

        return metaFinanceiraRepository
                .findAllByUsuario_IdUsuario(usuarioId)
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    public MetaFinanceiraResponse buscarPorId(Integer id) {
        Integer usuarioId = obterUsuarioId();

        MetaFinanceira meta = metaFinanceiraRepository
                .findByIdMetaAndUsuario_IdUsuario(id, usuarioId)
                .orElseThrow(() ->
                        new RuntimeException("Meta não encontrada."));

        return converterParaResponse(meta);
    }

    public MetaFinanceiraResponse atualizarMeta(
            Integer id, MetaFinanceiraRequest request) {

        Integer usuarioId = obterUsuarioId();

        MetaFinanceira meta = metaFinanceiraRepository
                .findByIdMetaAndUsuario_IdUsuario(id, usuarioId)
                .orElseThrow(() ->
                        new RuntimeException("Meta não encontrada."));

        meta.setNomeMeta(request.getNomeMeta());
        meta.setValorObjetivo(request.getValorObjetivo());
        meta.setDataLimite(request.getDataLimite());

        MetaFinanceira metaAtualizada =
                metaFinanceiraRepository.save(meta);

        return converterParaResponse(metaAtualizada);
    }

    public void excluirMeta(Integer id) {
        Integer usuarioId = obterUsuarioId();

        MetaFinanceira meta = metaFinanceiraRepository
                .findByIdMetaAndUsuario_IdUsuario(id, usuarioId)
                .orElseThrow(() ->
                        new RuntimeException("Meta não encontrada."));

        metaFinanceiraRepository.delete(meta);
    }

    private BigDecimal calcularValorAcumulado(MetaFinanceira meta) {

        List<MovimentacaoMeta> movimentacoes =
                movimentacaoMetaRepository.findByMetaFinanceira(meta);

        BigDecimal adicoes = movimentacoes.stream()
                .filter(m -> m.getTipoMovimentacao()
                        == TipoMovimentacaoMeta.ADICAO)
                .map(MovimentacaoMeta::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal retiradas = movimentacoes.stream()
                .filter(m -> m.getTipoMovimentacao()
                        == TipoMovimentacaoMeta.RETIRADA)
                .map(MovimentacaoMeta::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return adicoes.subtract(retiradas);
    }

    private MetaFinanceiraResponse converterParaResponse(
            MetaFinanceira meta) {

        BigDecimal valorAcumulado = calcularValorAcumulado(meta);

        return new MetaFinanceiraResponse(
                meta.getIdMeta(),
                meta.getNomeMeta(),
                meta.getValorObjetivo(),
                meta.getDataLimite(),
                valorAcumulado
        );
    }
}
