
package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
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

import com.example.demo.dto.OrcamentoRequest;
import com.example.demo.enums.TipoCategoria;
import com.example.demo.model.Categoria;
import com.example.demo.model.Orcamento;
import com.example.demo.model.Usuario;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.OrcamentoRepository;

@ExtendWith(MockitoExtension.class)
class OrcamentoServiceTest {

    @Mock
    OrcamentoRepository orcamentoRepository;

    @Mock
    CategoriaRepository categoriaRepository;

    @InjectMocks
    OrcamentoService service;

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

    private Categoria categoria() {
        Categoria c = new Categoria();
        c.setIdCategoria(2);
        c.setNomeCategoria("Alimentação");
        c.setTipoCategoria(TipoCategoria.DESPESA);
        return c;
    }

    private OrcamentoRequest request() {
        OrcamentoRequest r = new OrcamentoRequest();
        r.setValorLimite(new BigDecimal("800.00"));
        r.setMesReferencia(12);
        r.setAnoReferencia(2026);
        r.setCategoriaId(2);
        return r;
    }

    private Orcamento orcamento() {
        Orcamento o = new Orcamento();
        o.setIdOrcamento(4);
        o.setValorLimite(new BigDecimal("800.00"));
        o.setMesReferencia(12);
        o.setAnoReferencia(2026);
        o.setCategoria(categoria());

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(usuarioId);
        o.setUsuario(usuario);

        return o;
    }

    @Test
    void deveCriarOrcamentoComUsuario() {
        Usuario u = new Usuario();
        u.setIdUsuario(usuarioId);

        when(categoriaRepository.findById(2))
                .thenReturn(Optional.of(categoria()));

        when(orcamentoRepository.save(any())).thenAnswer(inv -> {
            Orcamento o = inv.getArgument(0);
            o.setIdOrcamento(4);
            return o;
        });

        var response = service.criarOrcamento(request(), u);

        assertEquals(4, response.id());
        verify(orcamentoRepository).save(argThat(o -> o.getUsuario() == u));
    }

    @Test
    void deveRejeitarCategoriaDeReceita() {
        Categoria c = categoria();
        c.setTipoCategoria(TipoCategoria.RECEITA);

        when(categoriaRepository.findById(2))
                .thenReturn(Optional.of(c));

        assertThrows(RuntimeException.class,
                () -> service.criarOrcamento(request(), new Usuario()));

        verify(orcamentoRepository, never()).save(any());
    }

    @Test
    void deveListarOrcamentosDoUsuarioAutenticado() {
        when(orcamentoRepository.findAllByUsuario_IdUsuario(usuarioId))
                .thenReturn(List.of(orcamento()));

        assertEquals(1, service.listarOrcamentos().size());

        verify(orcamentoRepository).findAllByUsuario_IdUsuario(usuarioId);
        verify(orcamentoRepository, never()).findAll();
    }

    @Test
    void deveBuscarOrcamentoDoUsuario() {
        when(orcamentoRepository.findByIdOrcamentoAndUsuario_IdUsuario(4, usuarioId))
                .thenReturn(Optional.of(orcamento()));

        assertEquals(4, service.buscarPorId(4).id());
    }

    @Test
    void deveFalharAoBuscarOrcamentoInexistenteOuDeOutroUsuario() {
        when(orcamentoRepository.findByIdOrcamentoAndUsuario_IdUsuario(99, usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.buscarPorId(99));
    }

    @Test
    void deveAtualizarOrcamentoDoUsuario() {
        Orcamento o = orcamento();

        when(orcamentoRepository.findByIdOrcamentoAndUsuario_IdUsuario(4, usuarioId))
                .thenReturn(Optional.of(o));

        when(categoriaRepository.findById(2))
                .thenReturn(Optional.of(categoria()));

        when(orcamentoRepository.save(o)).thenReturn(o);

        var response = service.atualizarOrcamento(4, request());

        assertEquals(4, response.id());
        verify(orcamentoRepository).save(o);
    }

    @Test
    void deveFalharAoAtualizarOrcamentoDeOutroUsuario() {
        when(orcamentoRepository.findByIdOrcamentoAndUsuario_IdUsuario(99, usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> service.atualizarOrcamento(99, request()));

        verify(orcamentoRepository, never()).save(any());
        verify(categoriaRepository, never()).findById(any());
    }

    @Test
    void deveExcluirOrcamentoDoUsuario() {
        Orcamento o = orcamento();

        when(orcamentoRepository.findByIdOrcamentoAndUsuario_IdUsuario(4, usuarioId))
                .thenReturn(Optional.of(o));

        service.excluirOrcamento(4);

        verify(orcamentoRepository).delete(o);
    }

    @Test
    void deveImpedirExclusaoDeOrcamentoDeOutroUsuario() {
        when(orcamentoRepository.findByIdOrcamentoAndUsuario_IdUsuario(99, usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.excluirOrcamento(99));

        verify(orcamentoRepository, never()).delete(any());
    }
}
