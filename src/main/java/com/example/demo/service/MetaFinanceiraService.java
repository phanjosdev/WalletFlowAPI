
package com.example.demo.service;

import com.example.demo.dto.MetaFinanceiraRequest;
import com.example.demo.dto.MetaFinanceiraResponse;
import com.example.demo.model.MetaFinanceira;
import com.example.demo.model.Usuario;
import com.example.demo.repository.MetaFinanceiraRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MetaFinanceiraService {

    private final MetaFinanceiraRepository metaFinanceiraRepository;

    public MetaFinanceiraService(MetaFinanceiraRepository metaFinanceiraRepository) {
        this.metaFinanceiraRepository = metaFinanceiraRepository;
    }

    public MetaFinanceiraResponse criarMeta(MetaFinanceiraRequest request, Usuario usuario) {
        MetaFinanceira meta = new MetaFinanceira();

        meta.setNomeMeta(request.getNomeMeta());
        meta.setValorObjetivo(request.getValorObjetivo());
        meta.setDataLimite(request.getDataLimite());
        meta.setUsuario(usuario);

        MetaFinanceira metaSalva = metaFinanceiraRepository.save(meta);

        return converterParaResponse(metaSalva);
    }

    public List<MetaFinanceiraResponse> listarMetas() {
        return metaFinanceiraRepository.findAll()
                .stream()
                .map(this::converterParaResponse)
                .toList();
    }

    public MetaFinanceiraResponse buscarPorId(Integer id) {
        MetaFinanceira meta = metaFinanceiraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meta não encontrada."));

        return converterParaResponse(meta);
    }

    public MetaFinanceiraResponse atualizarMeta(Integer id, MetaFinanceiraRequest request) {
        MetaFinanceira meta = metaFinanceiraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meta não encontrada."));

        meta.setNomeMeta(request.getNomeMeta());
        meta.setValorObjetivo(request.getValorObjetivo());
        meta.setDataLimite(request.getDataLimite());

        MetaFinanceira metaAtualizada = metaFinanceiraRepository.save(meta);

        return converterParaResponse(metaAtualizada);
    }

    public void excluirMeta(Integer id) {
        MetaFinanceira meta = metaFinanceiraRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Meta não encontrada."));

        metaFinanceiraRepository.delete(meta);
    }

    private MetaFinanceiraResponse converterParaResponse(MetaFinanceira meta) {
        return new MetaFinanceiraResponse(
                meta.getIdMeta(),
                meta.getNomeMeta(),
                meta.getValorObjetivo(),
                meta.getDataLimite(),
                BigDecimal.ZERO
        );
    }
}
