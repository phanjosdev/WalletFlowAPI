
package com.example.demo.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.demo.auth.AuthRequest;
import com.example.demo.auth.AuthResponse;
import com.example.demo.auth.AuthService;
import com.example.demo.model.Usuario;
import com.example.demo.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void deveRealizarLoginQuandoCredenciaisForemValidas() {

        AuthRequest request = new AuthRequest();
        request.setEmail("teste@walletflow.com");
        request.setSenha("Senha123");

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(1);
        usuario.setEmailUsuario("teste@walletflow.com");
        usuario.setSenhaUsuario("senha-criptografada");

        when(usuarioRepository.findByEmailUsuarioIgnoreCase(
                "teste@walletflow.com"))
                .thenReturn(Optional.of(usuario));

        when(passwordEncoder.matches(
                request.getSenha(),
                usuario.getSenhaUsuario()))
                .thenReturn(true);

        when(jwtService.gerarToken(1))
                .thenReturn("token-falso");

        AuthResponse response = authService.login(request);

        assertEquals("token-falso", response.token());

        verify(usuarioRepository).findByEmailUsuarioIgnoreCase(
                "teste@walletflow.com");

        verify(passwordEncoder).matches(
                "Senha123",
                "senha-criptografada");

        verify(jwtService).gerarToken(1);
    }

    @Test
    void deveLancarExcecaoQuandoEmailNaoExistir() {

        AuthRequest request = new AuthRequest();
        request.setEmail("inexistente@email.com");
        request.setSenha("Senha123");

        when(usuarioRepository.findByEmailUsuarioIgnoreCase(
                "inexistente@email.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request)
        );

        verify(passwordEncoder, never()).matches(any(), any());
        verify(jwtService, never()).gerarToken(any());
    }

    @Test
    void deveLancarExcecaoQuandoSenhaEstiverIncorreta() {

        AuthRequest request = new AuthRequest();
        request.setEmail("teste@walletflow.com");
        request.setSenha("SenhaErrada");

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(1);
        usuario.setEmailUsuario("teste@walletflow.com");
        usuario.setSenhaUsuario("senha-criptografada");

        when(usuarioRepository.findByEmailUsuarioIgnoreCase(
                "teste@walletflow.com"))
                .thenReturn(Optional.of(usuario));

        when(passwordEncoder.matches(
                "SenhaErrada",
                "senha-criptografada"))
                .thenReturn(false);

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request)
        );

        verify(jwtService, never()).gerarToken(any());
    }

    @Test
    void devePermitirLoginComEmailEmLetrasMaiusculas() {

        AuthRequest request = new AuthRequest();
        request.setEmail("TESTE@WALLETFLOW.COM");
        request.setSenha("Senha123");

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(1);
        usuario.setEmailUsuario("teste@walletflow.com");
        usuario.setSenhaUsuario("senha-criptografada");

        when(usuarioRepository.findByEmailUsuarioIgnoreCase(
                "teste@walletflow.com"))
                .thenReturn(Optional.of(usuario));

        when(passwordEncoder.matches(
                "Senha123",
                "senha-criptografada"))
                .thenReturn(true);

        when(jwtService.gerarToken(1))
                .thenReturn("token-falso");

        AuthResponse response = authService.login(request);

        assertEquals("token-falso", response.token());

        verify(usuarioRepository).findByEmailUsuarioIgnoreCase(
                "teste@walletflow.com");

        verify(jwtService).gerarToken(1);
    }
}
