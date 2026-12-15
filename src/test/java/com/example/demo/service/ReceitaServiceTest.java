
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
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import com.example.demo.dto.ReceitaRequest;
import com.example.demo.enums.TipoCategoria;
import com.example.demo.model.Categoria;
import com.example.demo.model.Receita;
import com.example.demo.model.Usuario;
import com.example.demo.repository.CategoriaRepository;
import com.example.demo.repository.ReceitaRepository;
import com.example.demo.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class ReceitaServiceTest {

    @Mock
    ReceitaRepository receitaRepository;

    @Mock
    CategoriaRepository categoriaRepository;

    @Mock
    UsuarioRepository usuarioRepository;

    @InjectMocks
    ReceitaService service;

    private final Integer usuarioId = 1;

    @BeforeEach
    void configurarAutenticacao() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        context.setAuthentication(
            new UsernamePasswordAuthenticationToken(usuarioId, null)
        );

        SecurityContextHolder.setContext(context);
    }

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(usuarioId);
        usuario.setNomeUsuario("Pedro");
        usuario.setEmailUsuario("pedro@email.com");
        return usuario;
    }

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
        r.setUsuario(usuario());
        return r;
    }

    @Test
    void deveCriarReceita() {
        Categoria c = categoria();

        when(usuarioRepository.findById(usuarioId))
            .thenReturn(Optional.of(usuario()));

        when(categoriaRepository.findById(1))
            .thenReturn(Optional.of(c));

        when(receitaRepository.save(any(Receita.class)))
            .thenAnswer(inv -> {
                Receita r = inv.getArgument(0);
                r.setIdReceita(10);
                return r;
            });

        var response = service.criarReceita(request());

        assertEquals(10, response.id());
        assertEquals("Salário", response.nome());

        verify(receitaRepository).save(argThat(r ->
            r.getCategoria() == c &&
            r.getUsuario().getIdUsuario().equals(usuarioId)
        ));
    }

    @Test
    void deveFalharSeCategoriaNaoExistirAoCriar() {
        when(usuarioRepository.findById(usuarioId))
            .thenReturn(Optional.of(usuario()));

        when(categoriaRepository.findById(1))
            .thenReturn(Optional.empty());

        assertThrows(
            RuntimeException.class,
            () -> service.criarReceita(request())
        );

        verify(receitaRepository, never()).save(any());
    }

    @Test
    void deveFalharSeCategoriaForDeDespesa() {
        Categoria c = categoria();
        c.setTipoCategoria(TipoCategoria.DESPESA);

        when(usuarioRepository.findById(usuarioId))
            .thenReturn(Optional.of(usuario()));

        when(categoriaRepository.findById(1))
            .thenReturn(Optional.of(c));

        assertThrows(
            RuntimeException.class,
            () -> service.criarReceita(request())
        );

        verify(receitaRepository, never()).save(any());
    }

    @Test
    void deveListarReceitas() {
        when(receitaRepository.findAllByUsuario_IdUsuario(usuarioId))
            .thenReturn(List.of(receita(categoria())));

        assertEquals(1, service.listarReceitas().size());

        verify(receitaRepository)
            .findAllByUsuario_IdUsuario(usuarioId);
    }

    @Test
    void deveBuscarReceita() {
        when(receitaRepository
            .findByIdReceitaAndUsuario_IdUsuario(10, usuarioId))
            .thenReturn(Optional.of(receita(categoria())));

        assertEquals(
            "Salário",
            service.buscarReceitaPorId(10).nome()
        );
    }

    @Test
    void deveFalharAoBuscarReceitaInexistente() {
        when(receitaRepository
            .findByIdReceitaAndUsuario_IdUsuario(99, usuarioId))
            .thenReturn(Optional.empty());

        assertThrows(
            RuntimeException.class,
            () -> service.buscarReceitaPorId(99)
        );
    }

    @Test
    void deveAtualizarReceita() {
        Receita existente = receita(categoria());

        when(receitaRepository
            .findByIdReceitaAndUsuario_IdUsuario(10, usuarioId))
            .thenReturn(Optional.of(existente));

        when(categoriaRepository.findById(1))
            .thenReturn(Optional.of(categoria()));

        when(receitaRepository.save(any(Receita.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        var response = service.atualizarReceita(10, request());

        assertEquals("Salário", response.nome());

        verify(receitaRepository).save(existente);
    }

    @Test
    void deveExcluirReceita() {
        Receita existente = receita(categoria());

        when(receitaRepository
            .findByIdReceitaAndUsuario_IdUsuario(10, usuarioId))
            .thenReturn(Optional.of(existente));

        service.excluirReceita(10);

        verify(receitaRepository).delete(existente);
    }

    @Test
    void deveFalharAoExcluirReceitaInexistente() {
        when(receitaRepository
            .findByIdReceitaAndUsuario_IdUsuario(99, usuarioId))
            .thenReturn(Optional.empty());

        assertThrows(
            RuntimeException.class,
            () -> service.excluirReceita(99)
        );

        verify(receitaRepository, never()).delete(any());
    }
}
