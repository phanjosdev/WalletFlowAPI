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

import com.example.demo.dto.MetaFinanceiraRequest;
import com.example.demo.model.MetaFinanceira;
import com.example.demo.model.Usuario;
import com.example.demo.repository.MetaFinanceiraRepository;

@ExtendWith(MockitoExtension.class)
class MetaFinanceiraServiceTest {
    @Mock MetaFinanceiraRepository repository;
    @InjectMocks MetaFinanceiraService service;

    private MetaFinanceiraRequest request() {
        MetaFinanceiraRequest r = new MetaFinanceiraRequest();
        r.setNomeMeta("Viagem");
        r.setValorObjetivo(new BigDecimal("5000.00"));
        r.setDataLimite(LocalDate.of(2027, 12, 1));
        return r;
    }

    private MetaFinanceira meta() {
        MetaFinanceira m = new MetaFinanceira();
        m.setIdMeta(1);
        m.setNomeMeta("Viagem");
        m.setValorObjetivo(new BigDecimal("5000.00"));
        m.setDataLimite(LocalDate.of(2027, 12, 1));
        return m;
    }

    @Test
    void deveCriarMetaAssociadaAoUsuario() {
        Usuario u = new Usuario();
        u.setIdUsuario(3);
        when(repository.save(any(MetaFinanceira.class))).thenAnswer(inv -> {
            MetaFinanceira m = inv.getArgument(0);
            m.setIdMeta(1);
            return m;
        });

        var response = service.criarMeta(request(), u);

        assertEquals(1, response.idMeta());
        verify(repository).save(argThat(m -> m.getUsuario() == u));
    }

    @Test
    void deveListarMetas() {
        when(repository.findAll()).thenReturn(List.of(meta()));
        assertEquals(1, service.listarMetas().size());
    }

    @Test
    void deveBuscarMeta() {
        when(repository.findById(1)).thenReturn(Optional.of(meta()));
        assertEquals("Viagem", service.buscarPorId(1).nomeMeta());
    }

    @Test
    void deveFalharAoBuscarMetaInexistente() {
        when(repository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.buscarPorId(99));
    }

    @Test
    void deveAtualizarMeta() {
        MetaFinanceira m = meta();
        when(repository.findById(1)).thenReturn(Optional.of(m));
        when(repository.save(m)).thenReturn(m);

        var response = service.atualizarMeta(1, request());

        assertEquals("Viagem", response.nomeMeta());
        verify(repository).save(m);
    }

    @Test
    void deveExcluirMeta() {
        MetaFinanceira m = meta();
        when(repository.findById(1)).thenReturn(Optional.of(m));
        service.excluirMeta(1);
        verify(repository).delete(m);
    }

    @Test
    void deveFalharAoExcluirMetaInexistente() {
        when(repository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.excluirMeta(99));
        verify(repository, never()).delete(any());
    }
}
