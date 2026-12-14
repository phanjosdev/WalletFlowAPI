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

import com.example.demo.dto.ReceitaRequest;
import com.example.demo.enums.TipoCategoria;
import com.example.demo.model.Categoria;
import com.example.demo.model.Receita;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.ReceitaRepository;

@ExtendWith(MockitoExtension.class)
class ReceitaServiceTest {
    @Mock ReceitaRepository receitaRepository;
    @Mock CategoriaRepository categoriaRepository;
    @InjectMocks ReceitaService service;

    private ReceitaRequest request() {
        ReceitaRequest r = new ReceitaRequest();
        r.setNome("Salário");
        r.setValor(new BigDecimal("2500.00"));
        r.setData(LocalDate.of(2026, 12, 1));
        r.setObservacao("Mensal");
        r.setCategoriaId(1);
        return r;
    }

    private Categoria categoria() {
        Categoria c = new Categoria();
        c.setIdCategoria(1);
        c.setNomeCategoria("Salário");
        c.setTipoCategoria(TipoCategoria.RECEITA);
        return c;
    }

    private Receita receita(Categoria c) {
        Receita r = new Receita();
        r.setIdReceita(10);
        r.setNome("Salário");
        r.setValor(new BigDecimal("2500.00"));
        r.setData(LocalDate.of(2026, 12, 1));
        r.setObservacao("Mensal");
        r.setCategoria(c);
        return r;
    }

    @Test
    void deveCriarReceita() {
        Categoria c = categoria();
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(c));
        when(receitaRepository.save(any(Receita.class))).thenAnswer(inv -> {
            Receita r = inv.getArgument(0);
            r.setIdReceita(10);
            return r;
        });

        var response = service.criarReceita(request());

        assertEquals(10, response.id());
        assertEquals("Salário", response.nome());
        verify(receitaRepository).save(argThat(r -> r.getCategoria() == c));
    }

    @Test
    void deveFalharSeCategoriaNaoExistirAoCriar() {
        when(categoriaRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.criarReceita(request()));
        verify(receitaRepository, never()).save(any());
    }

    @Test
    void deveFalharSeCategoriaForDeDespesa() {
        Categoria c = categoria();
        c.setTipoCategoria(TipoCategoria.DESPESA);
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(c));

        assertThrows(RuntimeException.class, () -> service.criarReceita(request()));
        verify(receitaRepository, never()).save(any());
    }

    @Test
    void deveListarReceitas() {
        when(receitaRepository.findAll()).thenReturn(List.of(receita(categoria())));
        assertEquals(1, service.listarReceitas().size());
    }

    @Test
    void deveBuscarReceita() {
        when(receitaRepository.findById(10)).thenReturn(Optional.of(receita(categoria())));
        assertEquals("Salário", service.buscarReceitaPorId(10).nome());
    }

    @Test
    void deveFalharAoBuscarReceitaInexistente() {
        when(receitaRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.buscarReceitaPorId(99));
    }

    @Test
    void deveAtualizarReceita() {
        Receita existente = receita(categoria());
        when(receitaRepository.findById(10)).thenReturn(Optional.of(existente));
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria()));
        when(receitaRepository.save(any(Receita.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = service.atualizarReceita(10, request());

        assertEquals("Salário", response.nome());
        verify(receitaRepository).save(existente);
    }

    @Test
    void deveExcluirReceita() {
        Receita existente = receita(categoria());
        when(receitaRepository.findById(10)).thenReturn(Optional.of(existente));
        service.excluirReceita(10);
        verify(receitaRepository).delete(existente);
    }

    @Test
    void deveFalharAoExcluirReceitaInexistente() {
        when(receitaRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.excluirReceita(99));
        verify(receitaRepository, never()).delete(any());
    }
}
