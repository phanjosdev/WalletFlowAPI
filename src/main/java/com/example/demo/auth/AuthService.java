package com.example.demo.auth;

import java.util.Locale;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.repository.UsuarioRepository;
import com.example.demo.security.JwtService;
import com.example.demo.model.Usuario;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(AuthRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioRepository
                .findByEmailUsuarioIgnoreCase(email)
                .orElseThrow(() -> new BadCredentialsException(
                        "E-mail ou senha inválidos."
                ));

        boolean senhaValida = passwordEncoder.matches(
                request.getSenha(),
                usuario.getSenhaUsuario()
        );

        if (!senhaValida) {
            throw new BadCredentialsException(
                    "E-mail ou senha inválidos."
            );
        }

        String token = jwtService.gerarToken(
                usuario.getIdUsuario()
        );

        return new AuthResponse(token);
    }
}