package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.enums.TipoCategoria;
import com.example.demo.model.Categoria;
import com.example.demo.repository.CategoriaRepository;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {
    @Mock CategoriaRepository repository;
    @InjectMocks CategoriaService service;

    @Test
    void deveListarCategorias() {
        Categoria c = new Categoria();
        c.setIdCategoria(1);
        c.setNomeCategoria("Salário");
        c.setTipoCategoria(TipoCategoria.RECEITA);
        when(repository.findAll()).thenReturn(List.of(c));

        var resultado = service.listarCategorias();

        assertEquals(1, resultado.size());
        assertEquals("Salário", resultado.get(0).nome());
        assertEquals(TipoCategoria.RECEITA, resultado.get(0).tipo());
    }

    @Test
    void deveBuscarCategoriaPorId() {
        Categoria c = new Categoria();
        c.setIdCategoria(2);
        c.setNomeCategoria("Alimentação");
        c.setTipoCategoria(TipoCategoria.DESPESA);
        when(repository.findById(2)).thenReturn(Optional.of(c));

        var resultado = service.buscarCategoriaPorId(2);

        assertEquals(2, resultado.id());
        assertEquals("Alimentação", resultado.nome());
    }

    @Test
    void deveFalharQuandoCategoriaNaoExistir() {
        when(repository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.buscarCategoriaPorId(99));
    }
}
