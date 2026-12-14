package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.dto.UsuarioRequest;
import com.example.demo.dto.UsuarioResponse;
import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {
    @Mock UsuarioRepository usuarioRepository;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks UsuarioService service;

    private UsuarioRequest request() {
        UsuarioRequest r = new UsuarioRequest();
        r.setNome("Pedro");
        r.setEmail("pedro@email.com");
        r.setSenha("Senha123");
        r.setDataNascimento(LocalDate.of(2008, 1, 1));
        return r;
    }

    @Test
    void deveCriarUsuarioComSenhaCriptografada() {
        when(passwordEncoder.encode("Senha123")).thenReturn("hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> {
            Usuario u = inv.getArgument(0);
            u.setIdUsuario(1);
            return u;
        });

        UsuarioResponse response = service.criarUsuario(request());

        assertEquals(1, response.id());
        assertEquals("Pedro", response.nome());
        assertEquals("pedro@email.com", response.email());
        verify(passwordEncoder).encode("Senha123");
        verify(usuarioRepository).save(argThat(u -> "hash".equals(u.getSenhaUsuario())));
    }

    @Test
    void deveAtualizarUsuarioExistente() {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(1);
        usuario.setDataNascimento(LocalDate.of(2008, 1, 1));
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.encode("Senha123")).thenReturn("novo-hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponse response = service.atualizarUsuario(1, request());

        assertEquals("Pedro", response.nome());
        assertEquals("novo-hash", usuario.getSenhaUsuario());
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void deveFalharAoAtualizarUsuarioInexistente() {
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.atualizarUsuario(99, request()));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveExcluirUsuarioExistente() {
        Usuario usuario = new Usuario();
        when(usuarioRepository.findById(1)).thenReturn(Optional.of(usuario));

        service.excluirUsuario(1);

        verify(usuarioRepository).delete(usuario);
    }

    @Test
    void deveFalharAoExcluirUsuarioInexistente() {
        when(usuarioRepository.findById(99)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> service.excluirUsuario(99));
        verify(usuarioRepository, never()).delete(any());
    }
}
