
package com.example.demo.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    private final SecretKey chave;
    private final long expiracao;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration}") long expiracao) {

        this.chave = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(secret)
        );

        this.expiracao = expiracao;
    }

    public String gerarToken(Integer idUsuario) {

        Date agora = new Date();

        return Jwts.builder()
                .subject(idUsuario.toString())
                .issuedAt(agora)
                .expiration(new Date(agora.getTime() + expiracao))
                .signWith(chave)
                .compact();
    }

    public boolean tokenValido(String token) {

        try {
            String subject = Jwts.parser()
                    .verifyWith(chave)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getSubject();

            return subject != null && Integer.parseInt(subject) > 0;

        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Integer extrairIdUsuario(String token) {

        String subject = Jwts.parser()
                .verifyWith(chave)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();

        return Integer.valueOf(subject);
    }
}
