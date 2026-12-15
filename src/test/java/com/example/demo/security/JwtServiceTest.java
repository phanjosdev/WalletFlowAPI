
package com.example.demo.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

class JwtServiceTest {

    private static final String SECRET = Base64.getEncoder()
            .encodeToString(
                    "0123456789abcdef0123456789abcdef"
                            .getBytes(StandardCharsets.UTF_8)
            );

    private JwtService jwtService;

    @BeforeEach
    void configurar() {
        jwtService = new JwtService(SECRET, 86400000L);
    }

    @Test
    void deveGerarTokenValido() {
        String token = jwtService.gerarToken(1);

        assertTrue(jwtService.tokenValido(token));
    }

    @Test
    void deveExtrairIdUsuarioDoToken() {
        String token = jwtService.gerarToken(25);

        Integer idUsuario = jwtService.extrairIdUsuario(token);

        assertEquals(25, idUsuario);
    }

    @Test
    void deveRejeitarTokenExpirado() {
        JwtService servicoExpirado = new JwtService(SECRET, -1000L);

        String token = servicoExpirado.gerarToken(1);

        assertFalse(jwtService.tokenValido(token));
    }

    @Test
    void deveRejeitarTokenComAssinaturaInvalida() {
        String outraChave = Base64.getEncoder()
                .encodeToString(
                        "abcdef0123456789abcdef0123456789"
                                .getBytes(StandardCharsets.UTF_8)
                );

        JwtService outroServico = new JwtService(outraChave, 86400000L);

        String token = outroServico.gerarToken(1);

        assertFalse(jwtService.tokenValido(token));
    }

    @Test
    void deveRejeitarTokenComIdentificadorInvalido() {
        SecretKey chave = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(SECRET)
        );

        Date agora = new Date();

        String token = Jwts.builder()
                .subject("identificador-invalido")
                .issuedAt(agora)
                .expiration(new Date(agora.getTime() + 60000))
                .signWith(chave)
                .compact();

        assertFalse(jwtService.tokenValido(token));
    }
}

