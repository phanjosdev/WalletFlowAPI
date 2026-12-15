
package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.demo.dto.MovimentacaoMetaRequest;
import com.example.demo.enums.TipoMovimentacaoMeta;
import com.example.demo.model.MetaFinanceira;
import com.example.demo.model.MovimentacaoMeta;
import com.example.demo.model.Usuario;
import com.example.demo.repository.MetaFinanceiraRepository;
import com.example.demo.repository.MovimentacaoMetaRepository;

@ExtendWith(MockitoExtension.class)
class MovimentacaoMetaServiceTest {

    @Mock
    MovimentacaoMetaRepository movimentacaoRepository;

    @Mock
    MetaFinanceiraRepository metaRepository;

    @InjectMocks
    MovimentacaoMetaService service;

    private final Integer usuarioId = 7;

    @BeforeEach
    void configurarUsuarioAutenticado() {
        var authentication =
                new UsernamePasswordAuthenticationToken(usuarioId, null);

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    private MetaFinanceira meta() {
        MetaFinanceira m = new MetaFinanceira();
        m.setIdMeta(1);

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(usuarioId);
        m.setUsuario(usuario);

        return m;
    }

    private MovimentacaoMeta movimentacao(
            BigDecimal valor,
            TipoMovimentacaoMeta tipo) {

        MovimentacaoMeta m = new MovimentacaoMeta();
        m.setIdMovimentacao(5);
        m.setValor(valor);
        m.setData(LocalDate.of(2026, 12, 1));
        m.setTipoMovimentacao(tipo);
        m.setMetaFinanceira(meta());

        return m;
    }

    private MovimentacaoMetaRequest request(
            BigDecimal valor,
            TipoMovimentacaoMeta tipo) {

        MovimentacaoMetaRequest r = new MovimentacaoMetaRequest();
        r.setValor(valor);
        r.setData(LocalDate.of(2026, 12, 1));
        r.setTipoMovimentacao(tipo);

        return r;
    }

    @Test
    void deveCriarAdicao() {
        MetaFinanceira meta = meta();

        when(metaRepository.buscarMetaComBloqueio(1, usuarioId))
                .thenReturn(Optional.of(meta));

        when(movimentacaoRepository.findByMetaFinanceira(meta))
                .thenReturn(List.of());

        when(movimentacaoRepository.save(any())).thenAnswer(inv -> {
            MovimentacaoMeta m = inv.getArgument(0);
            m.setIdMovimentacao(5);
            return m;
        });

        var response = service.criarMovimentacao(
                1,
                request(new BigDecimal("100.00"), TipoMovimentacaoMeta.ADICAO)
        );

        assertEquals(5, response.idMovimentacao());

        verify(metaRepository).buscarMetaComBloqueio(1, usuarioId);
        verify(movimentacaoRepository).save(any(MovimentacaoMeta.class));
    }

    @Test
    void devePermitirRetiradaDentroDoSaldo() {
        MetaFinanceira meta = meta();

        when(metaRepository.buscarMetaComBloqueio(1, usuarioId))
                .thenReturn(Optional.of(meta));

        when(movimentacaoRepository.findByMetaFinanceira(meta))
                .thenReturn(List.of(
                        movimentacao(
                                new BigDecimal("200.00"),
                                TipoMovimentacaoMeta.ADICAO
                        )
                ));

        when(movimentacaoRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        assertDoesNotThrow(() -> service.criarMovimentacao(
                1,
                request(new BigDecimal("50.00"), TipoMovimentacaoMeta.RETIRADA)
        ));

        verify(metaRepository).buscarMetaComBloqueio(1, usuarioId);
        verify(movimentacaoRepository).save(any(MovimentacaoMeta.class));
    }

    @Test
    void deveImpedirRetiradaAcimaDoSaldo() {
        MetaFinanceira meta = meta();

        when(metaRepository.buscarMetaComBloqueio(1, usuarioId))
                .thenReturn(Optional.of(meta));

        when(movimentacaoRepository.findByMetaFinanceira(meta))
                .thenReturn(List.of(
                        movimentacao(
                                new BigDecimal("100.00"),
                                TipoMovimentacaoMeta.ADICAO
                        )
                ));

        assertThrows(RuntimeException.class, () -> service.criarMovimentacao(
                1,
                request(new BigDecimal("150.00"), TipoMovimentacaoMeta.RETIRADA)
        ));

        verify(metaRepository).buscarMetaComBloqueio(1, usuarioId);
        verify(movimentacaoRepository, never()).save(any());
    }

    @Test
    void deveFalharQuandoMetaNaoExistirOuNaoPertencerAoUsuarioAoCriar() {
        when(metaRepository.buscarMetaComBloqueio(99, usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.criarMovimentacao(
                99,
                request(new BigDecimal("10.00"), TipoMovimentacaoMeta.ADICAO)
        ));

        verify(metaRepository).buscarMetaComBloqueio(99, usuarioId);
        verify(movimentacaoRepository, never()).save(any());
    }

    @Test
    void deveListarMovimentacoesDaMetaDoUsuario() {
        MetaFinanceira meta = meta();

        when(metaRepository.findByIdMetaAndUsuario_IdUsuario(1, usuarioId))
                .thenReturn(Optional.of(meta));

        when(movimentacaoRepository.findByMetaFinanceira(meta))
                .thenReturn(List.of(
                        movimentacao(
                                new BigDecimal("100.00"),
                                TipoMovimentacaoMeta.ADICAO
                        )
                ));

        assertEquals(1, service.listarPorMeta(1).size());

        verify(metaRepository).findByIdMetaAndUsuario_IdUsuario(1, usuarioId);
    }

    @Test
    void deveFalharAoListarMovimentacoesDeMetaDeOutroUsuario() {
        when(metaRepository.findByIdMetaAndUsuario_IdUsuario(99, usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.listarPorMeta(99));

        verify(movimentacaoRepository, never()).findByMetaFinanceira(any());
    }

    @Test
    void deveBuscarMovimentacaoDoUsuario() {
        when(movimentacaoRepository
                .findByIdMovimentacaoAndMetaFinanceira_Usuario_IdUsuario(5, usuarioId))
                .thenReturn(Optional.of(
                        movimentacao(
                                new BigDecimal("100.00"),
                                TipoMovimentacaoMeta.ADICAO
                        )
                ));

        assertEquals(5, service.buscarPorId(5).idMovimentacao());
    }

    @Test
    void deveFalharAoBuscarMovimentacaoDeOutroUsuario() {
        when(movimentacaoRepository
                .findByIdMovimentacaoAndMetaFinanceira_Usuario_IdUsuario(99, usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.buscarPorId(99));
    }

    @Test
    void deveExcluirMovimentacaoDoUsuario() {
        MovimentacaoMeta m = movimentacao(
                new BigDecimal("100.00"),
                TipoMovimentacaoMeta.ADICAO
        );

        when(movimentacaoRepository
                .findByIdMovimentacaoAndMetaFinanceira_Usuario_IdUsuario(5, usuarioId))
                .thenReturn(Optional.of(m));

        service.excluirMovimentacao(5);

        verify(movimentacaoRepository).delete(m);
    }

    @Test
    void deveImpedirExclusaoDeMovimentacaoDeOutroUsuario() {
        when(movimentacaoRepository
                .findByIdMovimentacaoAndMetaFinanceira_Usuario_IdUsuario(99, usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.excluirMovimentacao(99));

        verify(movimentacaoRepository, never()).delete(any());
    }
}
