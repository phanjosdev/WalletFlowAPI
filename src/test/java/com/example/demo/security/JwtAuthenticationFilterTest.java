
package com.example.demo.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

import java.io.IOException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.ServletException;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    private JwtAuthenticationFilter filter;

    @BeforeEach
    void configurar() {
        filter = new JwtAuthenticationFilter(jwtService);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void limparContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveContinuarQuandoHeaderAuthorizationNaoExistir()
            throws ServletException, IOException {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verifyNoInteractions(jwtService);
    }

    @Test
    void deveIgnorarHeaderQueNaoComecaComBearer()
            throws ServletException, IOException {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic token-invalido");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verifyNoInteractions(jwtService);
    }

    @Test
    void naoDeveAutenticarQuandoTokenForInvalido()
            throws ServletException, IOException {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-invalido");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        when(jwtService.tokenValido("token-invalido"))
                .thenReturn(false);

        filter.doFilter(request, response, chain);

        assertNull(
                SecurityContextHolder.getContext().getAuthentication()
        );

        verify(jwtService).tokenValido("token-invalido");
        verify(jwtService, never()).extrairIdUsuario(anyString());
    }

    @Test
    void deveAutenticarQuandoTokenForValido()
            throws ServletException, IOException {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-valido");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        when(jwtService.tokenValido("token-valido"))
                .thenReturn(true);

        when(jwtService.extrairIdUsuario("token-valido"))
                .thenReturn(7);

        filter.doFilter(request, response, chain);

        var authentication = SecurityContextHolder.getContext()
                .getAuthentication();

        assertNotNull(authentication);
        assertEquals(7, authentication.getPrincipal());
        assertTrue(authentication.isAuthenticated());

        verify(jwtService).tokenValido("token-valido");
        verify(jwtService).extrairIdUsuario("token-valido");
    }

    @Test
    void naoDeveSubstituirAutenticacaoJaExistente()
            throws ServletException, IOException {

        var autenticacaoExistente =
                new UsernamePasswordAuthenticationToken(
                        99,
                        null,
                        java.util.Collections.emptyList()
                );

        SecurityContextHolder.getContext()
                .setAuthentication(autenticacaoExistente);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer token-valido");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        when(jwtService.tokenValido("token-valido"))
                .thenReturn(true);

        filter.doFilter(request, response, chain);

        assertEquals(
                99,
                SecurityContextHolder.getContext()
                        .getAuthentication()
                        .getPrincipal()
        );

        verify(jwtService, never()).extrairIdUsuario(anyString());
    }
}
