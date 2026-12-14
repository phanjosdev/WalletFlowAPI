package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.OrcamentoRequest;
import com.example.demo.enums.TipoCategoria;
import com.example.demo.model.Categoria;
import com.example.demo.model.Orcamento;
import com.example.demo.model.Usuario;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.OrcamentoRepository;

@ExtendWith(MockitoExtension.class)
class OrcamentoServiceTest {
    @Mock OrcamentoRepository orcamentoRepository;
    @Mock CategoriaRepository categoriaRepository;
    @InjectMocks OrcamentoService service;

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
        return o;
    }

    @Test
    void deveCriarOrcamentoComUsuario() {
        Usuario u = new Usuario();
        u.setIdUsuario(7);
        when(categoriaRepository.findById(2)).thenReturn(Optional.of(categoria()));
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
        when(categoriaRepository.findById(2)).thenReturn(Optional.of(c));

        assertThrows(RuntimeException.class,
                () -> service.criarOrcamento(request(), new Usuario()));
        verify(orcamentoRepository, never()).save(any());
    }

    @Test
    void deveListarOrcamentos() {
        when(orcamentoRepository.findAll()).thenReturn(List.of(orcamento()));
        assertEquals(1, service.listarOrcamentos().size());
    }

    @Test
    void deveBuscarOrcamento() {
        when(orcamentoRepository.findById(4)).thenReturn(Optional.of(orcamento()));
        assertEquals(4, service.buscarPorId(4).id());
    }

    @Test
    void deveFalharAoBuscarOrcamentoInexistente() {
        when(orcamentoRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.buscarPorId(99));
    }

    @Test
    void deveAtualizarOrcamento() {
        Orcamento o = orcamento();
        when(orcamentoRepository.findById(4)).thenReturn(Optional.of(o));
        when(categoriaRepository.findById(2)).thenReturn(Optional.of(categoria()));
        when(orcamentoRepository.save(o)).thenReturn(o);

        var response = service.atualizarOrcamento(4, request());

        assertEquals(4, response.id());
        verify(orcamentoRepository).save(o);
    }

    @Test
    void deveExcluirOrcamento() {
        Orcamento o = orcamento();
        when(orcamentoRepository.findById(4)).thenReturn(Optional.of(o));
        service.excluirOrcamento(4);
        verify(orcamentoRepository).delete(o);
    }
}
