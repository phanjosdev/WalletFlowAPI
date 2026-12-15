
package com.example.demo.service;

import com.example.demo.dto.UsuarioRequest;
import com.example.demo.dto.UsuarioResponse;
import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private final Integer usuarioId = 1;

    @BeforeEach
    void configurarAutenticacao() {
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(usuarioId, null);

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    private UsuarioRequest request() {
        UsuarioRequest request = new UsuarioRequest();

        request.setNome("Usuario Teste");
        request.setEmail("usuario.teste@example.com");
        request.setSenha("SenhaTeste123");
        request.setDataNascimento(LocalDate.of(1995, 5, 10));

        return request;
    }

    @Test
    void deveCriarUsuarioComSenhaCriptografada() {
        UsuarioRequest request = request();

        when(passwordEncoder.encode("SenhaTeste123"))
                .thenReturn("hash");

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioResponse response = usuarioService.criarUsuario(request);

        assertNotNull(response);
        assertEquals("Usuario Teste", response.nome());
        assertEquals("usuario.teste@example.com", response.email());
        assertEquals(LocalDate.of(1995, 5, 10), response.dataNascimento());

        verify(passwordEncoder).encode("SenhaTeste123");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void deveAtualizarUsuarioExistente() {
        UsuarioRequest request = request();

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(usuarioId);
        usuario.setNomeUsuario("Nome antigo");
        usuario.setEmailUsuario("antigo@example.com");
        usuario.setSenhaUsuario("senha-antiga");
        usuario.setDataNascimento(LocalDate.of(1990, 1, 1));

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        when(passwordEncoder.encode("SenhaTeste123"))
                .thenReturn("novo-hash");

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UsuarioResponse response =
                usuarioService.atualizarUsuario(usuarioId, request);

        assertNotNull(response);
        assertEquals("Usuario Teste", response.nome());
        assertEquals("usuario.teste@example.com", response.email());
        assertEquals(LocalDate.of(1995, 5, 10), response.dataNascimento());

        assertEquals("novo-hash", usuario.getSenhaUsuario());

        verify(usuarioRepository).findById(usuarioId);
        verify(passwordEncoder).encode("SenhaTeste123");
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveLancarExcecaoAoAtualizarUsuarioInexistente() {
        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> usuarioService.atualizarUsuario(usuarioId, request())
        );

        verify(usuarioRepository).findById(usuarioId);
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void deveImpedirAtualizacaoDeOutraConta() {
        Integer outroUsuarioId = 2;

        assertThrows(
                AccessDeniedException.class,
                () -> usuarioService.atualizarUsuario(outroUsuarioId, request())
        );

        verify(usuarioRepository, never()).findById(any());
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }

    @Test
    void deveExcluirUsuarioExistente() {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(usuarioId);

        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.of(usuario));

        usuarioService.excluirUsuario(usuarioId);

        verify(usuarioRepository).findById(usuarioId);
        verify(usuarioRepository).delete(usuario);
    }

    @Test
    void deveLancarExcecaoAoExcluirUsuarioInexistente() {
        when(usuarioRepository.findById(usuarioId))
                .thenReturn(Optional.empty());

        assertThrows(
                RuntimeException.class,
                () -> usuarioService.excluirUsuario(usuarioId)
        );

        verify(usuarioRepository).findById(usuarioId);
        verify(usuarioRepository, never()).delete(any(Usuario.class));
    }

    @Test
    void deveImpedirExclusaoDeOutraConta() {
        Integer outroUsuarioId = 2;

        assertThrows(
                AccessDeniedException.class,
                () -> usuarioService.excluirUsuario(outroUsuarioId)
        );

        verify(usuarioRepository, never()).findById(any());
        verify(usuarioRepository, never()).delete(any(Usuario.class));
    }
}
