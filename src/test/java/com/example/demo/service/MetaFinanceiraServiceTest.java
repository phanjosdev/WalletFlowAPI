
package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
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

import com.example.demo.dto.MetaFinanceiraRequest;
import com.example.demo.model.MetaFinanceira;
import com.example.demo.model.Usuario;
import com.example.demo.repository.MetaFinanceiraRepository;

@ExtendWith(MockitoExtension.class)
class MetaFinanceiraServiceTest {

    @Mock
    MetaFinanceiraRepository repository;

    @InjectMocks
    MetaFinanceiraService service;

    private final Integer usuarioId = 3;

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

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(usuarioId);
        m.setUsuario(usuario);

        return m;
    }

    @Test
    void deveCriarMetaAssociadaAoUsuario() {
        Usuario u = new Usuario();
        u.setIdUsuario(usuarioId);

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
    void deveListarMetasDoUsuarioAutenticado() {
        when(repository.findAllByUsuario_IdUsuario(usuarioId))
                .thenReturn(List.of(meta()));

        assertEquals(1, service.listarMetas().size());

        verify(repository).findAllByUsuario_IdUsuario(usuarioId);
        verify(repository, never()).findAll();
    }

    @Test
    void deveBuscarMetaDoUsuarioAutenticado() {
        when(repository.findByIdMetaAndUsuario_IdUsuario(1, usuarioId))
                .thenReturn(Optional.of(meta()));

        assertEquals("Viagem", service.buscarPorId(1).nomeMeta());

        verify(repository).findByIdMetaAndUsuario_IdUsuario(1, usuarioId);
    }

    @Test
    void deveFalharAoBuscarMetaInexistenteOuDeOutroUsuario() {
        when(repository.findByIdMetaAndUsuario_IdUsuario(99, usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.buscarPorId(99));
    }

    @Test
    void deveAtualizarMetaDoUsuarioAutenticado() {
        MetaFinanceira m = meta();

        when(repository.findByIdMetaAndUsuario_IdUsuario(1, usuarioId))
                .thenReturn(Optional.of(m));

        when(repository.save(m)).thenReturn(m);

        var response = service.atualizarMeta(1, request());

        assertEquals("Viagem", response.nomeMeta());

        verify(repository).findByIdMetaAndUsuario_IdUsuario(1, usuarioId);
        verify(repository).save(m);
    }

    @Test
    void deveExcluirMetaDoUsuarioAutenticado() {
        MetaFinanceira m = meta();

        when(repository.findByIdMetaAndUsuario_IdUsuario(1, usuarioId))
                .thenReturn(Optional.of(m));

        service.excluirMeta(1);

        verify(repository).findByIdMetaAndUsuario_IdUsuario(1, usuarioId);
        verify(repository).delete(m);
    }

    @Test
    void deveFalharAoExcluirMetaInexistenteOuDeOutroUsuario() {
        when(repository.findByIdMetaAndUsuario_IdUsuario(99, usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> service.excluirMeta(99));

        verify(repository, never()).delete(any());
    }
}
