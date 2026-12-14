package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.demo.dto.DespesaRequest;
import com.example.demo.enums.TipoCategoria;
import com.example.demo.model.Categoria;
import com.example.demo.model.Despesa;
import com.example.demo.model.Usuario;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.DespesaRepository;
import com.example.demo.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class DespesaServiceTest {
    @Mock DespesaRepository despesaRepository;
    @Mock CategoriaRepository categoriaRepository;
    @Mock UsuarioRepository usuarioRepository;
    @InjectMocks DespesaService service;

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    private void autenticar() {
        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken(7, null, List.of()));
    }

    private Usuario usuario() {
        Usuario u = new Usuario();
        u.setIdUsuario(7);
        return u;
    }

    private Categoria categoria() {
        Categoria c = new Categoria();
        c.setIdCategoria(1);
        c.setNomeCategoria("Alimentação");
        c.setTipoCategoria(TipoCategoria.DESPESA);
        return c;
    }

    private DespesaRequest request() {
        DespesaRequest r = new DespesaRequest();
        r.setNome("Mercado");
        r.setValor(new BigDecimal("150.00"));
        r.setData(LocalDate.of(2026, 12, 1));
        r.setObservacao("Compras");
        r.setCategoriaId(1);
        return r;
    }

    private Despesa despesa() {
        Despesa d = new Despesa();
        d.setIdDespesa(10);
        d.setNome("Mercado");
        d.setValor(new BigDecimal("150.00"));
        d.setData(LocalDate.of(2026, 12, 1));
        d.setObservacao("Compras");
        d.setCategoria(categoria());
        d.setUsuario(usuario());
        return d;
    }

    @Test
    void deveCriarDespesaAssociadaAoUsuarioAutenticado() {
        autenticar();
        when(usuarioRepository.findById(7)).thenReturn(Optional.of(usuario()));
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria()));
        when(despesaRepository.save(any(Despesa.class))).thenAnswer(inv -> {
            Despesa d = inv.getArgument(0);
            d.setIdDespesa(10);
            return d;
        });

        var response = service.criarDespesa(request());

        assertEquals(10, response.id());
        verify(despesaRepository).save(argThat(d -> d.getUsuario().getIdUsuario().equals(7)));
    }

    @Test
    void deveFalharQuandoUsuarioNaoExistir() {
        autenticar();
        when(usuarioRepository.findById(7)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.criarDespesa(request()));
        verify(despesaRepository, never()).save(any());
    }

    @Test
    void deveFalharQuandoCategoriaNaoExistir() {
        autenticar();
        when(usuarioRepository.findById(7)).thenReturn(Optional.of(usuario()));
        when(categoriaRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.criarDespesa(request()));
        verify(despesaRepository, never()).save(any());
    }

    @Test
    void deveFalharQuandoCategoriaForDeReceita() {
        autenticar();
        Categoria c = categoria();
        c.setTipoCategoria(TipoCategoria.RECEITA);
        when(usuarioRepository.findById(7)).thenReturn(Optional.of(usuario()));
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(c));

        assertThrows(RuntimeException.class, () -> service.criarDespesa(request()));
        verify(despesaRepository, never()).save(any());
    }

    @Test
    void deveListarDespesas() {
        when(despesaRepository.findAll()).thenReturn(List.of(despesa()));
        assertEquals(1, service.listarDespesas().size());
    }

    @Test
    void deveBuscarDespesa() {
        when(despesaRepository.findById(10)).thenReturn(Optional.of(despesa()));
        assertEquals("Mercado", service.buscarDespesaPorId(10).nome());
    }

    @Test
    void deveFalharAoBuscarDespesaInexistente() {
        when(despesaRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.buscarDespesaPorId(99));
    }

    @Test
    void deveAtualizarDespesa() {
        Despesa existente = despesa();
        when(despesaRepository.findById(10)).thenReturn(Optional.of(existente));
        when(categoriaRepository.findById(1)).thenReturn(Optional.of(categoria()));
        when(despesaRepository.save(any(Despesa.class))).thenAnswer(inv -> inv.getArgument(0));

        var response = service.atualizarDespesa(10, request());

        assertEquals("Mercado", response.nome());
        verify(despesaRepository).save(existente);
    }

    @Test
    void deveExcluirDespesa() {
        Despesa existente = despesa();
        when(despesaRepository.findById(10)).thenReturn(Optional.of(existente));
        service.excluirDespesa(10);
        verify(despesaRepository).delete(existente);
    }

    @Test
    void deveFalharAoExcluirDespesaInexistente() {
        when(despesaRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.excluirDespesa(99));
        verify(despesaRepository, never()).delete(any());
    }
}
