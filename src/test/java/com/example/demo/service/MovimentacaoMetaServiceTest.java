package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.MovimentacaoMetaRequest;
import com.example.demo.enums.TipoMovimentacaoMeta;
import com.example.demo.model.MetaFinanceira;
import com.example.demo.model.MovimentacaoMeta;
import com.example.demo.repository.MetaFinanceiraRepository;
import com.example.demo.repository.MovimentacaoMetaRepository;

@ExtendWith(MockitoExtension.class)
class MovimentacaoMetaServiceTest {
    @Mock MovimentacaoMetaRepository movimentacaoRepository;
    @Mock MetaFinanceiraRepository metaRepository;
    @InjectMocks MovimentacaoMetaService service;

    private MetaFinanceira meta() {
        MetaFinanceira m = new MetaFinanceira();
        m.setIdMeta(1);
        return m;
    }

    private MovimentacaoMeta movimentacao(BigDecimal valor, TipoMovimentacaoMeta tipo) {
        MovimentacaoMeta m = new MovimentacaoMeta();
        m.setIdMovimentacao(5);
        m.setValor(valor);
        m.setData(LocalDate.of(2026, 12, 1));
        m.setTipoMovimentacao(tipo);
        m.setMetaFinanceira(meta());
        return m;
    }

    private MovimentacaoMetaRequest request(BigDecimal valor, TipoMovimentacaoMeta tipo) {
        MovimentacaoMetaRequest r = new MovimentacaoMetaRequest();
        r.setValor(valor);
        r.setData(LocalDate.of(2026, 12, 1));
        r.setTipoMovimentacao(tipo);
        return r;
    }

    @Test
    void deveCriarAdicao() {
        when(metaRepository.findById(1)).thenReturn(Optional.of(meta()));
        when(movimentacaoRepository.findByMetaFinanceira(any())).thenReturn(List.of());
        when(movimentacaoRepository.save(any())).thenAnswer(inv -> {
            MovimentacaoMeta m = inv.getArgument(0);
            m.setIdMovimentacao(5);
            return m;
        });

        var response = service.criarMovimentacao(1,
                request(new BigDecimal("100.00"), TipoMovimentacaoMeta.ADICAO));

        assertEquals(5, response.idMovimentacao());
        verify(movimentacaoRepository).save(any(MovimentacaoMeta.class));
    }

    @Test
    void devePermitirRetiradaDentroDoSaldo() {
        MetaFinanceira meta = meta();
        when(metaRepository.findById(1)).thenReturn(Optional.of(meta));
        when(movimentacaoRepository.findByMetaFinanceira(meta))
                .thenReturn(List.of(movimentacao(new BigDecimal("200.00"), TipoMovimentacaoMeta.ADICAO)));
        when(movimentacaoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertDoesNotThrow(() -> service.criarMovimentacao(1,
                request(new BigDecimal("50.00"), TipoMovimentacaoMeta.RETIRADA)));
    }

    @Test
    void deveImpedirRetiradaAcimaDoSaldo() {
        MetaFinanceira meta = meta();
        when(metaRepository.findById(1)).thenReturn(Optional.of(meta));
        when(movimentacaoRepository.findByMetaFinanceira(meta))
                .thenReturn(List.of(movimentacao(new BigDecimal("100.00"), TipoMovimentacaoMeta.ADICAO)));

        assertThrows(RuntimeException.class, () -> service.criarMovimentacao(1,
                request(new BigDecimal("150.00"), TipoMovimentacaoMeta.RETIRADA)));
        verify(movimentacaoRepository, never()).save(any());
    }

    @Test
    void deveFalharQuandoMetaNaoExistirAoCriar() {
        when(metaRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.criarMovimentacao(99,
                request(new BigDecimal("10.00"), TipoMovimentacaoMeta.ADICAO)));
    }

    @Test
    void deveListarMovimentacoesDaMeta() {
        MetaFinanceira meta = meta();
        when(metaRepository.findById(1)).thenReturn(Optional.of(meta));
        when(movimentacaoRepository.findByMetaFinanceira(meta)).thenReturn(
                List.of(movimentacao(new BigDecimal("100.00"), TipoMovimentacaoMeta.ADICAO)));
        assertEquals(1, service.listarPorMeta(1).size());
    }

    @Test
    void deveFalharAoListarMovimentacoesDeMetaInexistente() {
        when(metaRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.listarPorMeta(99));
    }

    @Test
    void deveBuscarMovimentacao() {
        when(movimentacaoRepository.findById(5)).thenReturn(
                Optional.of(movimentacao(new BigDecimal("100.00"), TipoMovimentacaoMeta.ADICAO)));
        assertEquals(5, service.buscarPorId(5).idMovimentacao());
    }

    @Test
    void deveExcluirMovimentacao() {
        MovimentacaoMeta m = movimentacao(new BigDecimal("100.00"), TipoMovimentacaoMeta.ADICAO);
        when(movimentacaoRepository.findById(5)).thenReturn(Optional.of(m));
        service.excluirMovimentacao(5);
        verify(movimentacaoRepository).delete(m);
    }
}
