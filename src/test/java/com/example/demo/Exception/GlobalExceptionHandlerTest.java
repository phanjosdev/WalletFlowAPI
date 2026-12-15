
package com.example.demo.Exception;

import com.example.demo.exception.GlobalExceptionHandler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void configurar() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void deveRetornar400QuandoDadosForemInvalidos() {

        BindingResult bindingResult = new BeanPropertyBindingResult(
                new Object(), "request"
        );

        bindingResult.addError(
                new FieldError(
                        "request",
                        "email",
                        "E-mail inválido."
                )
        );

        MethodArgumentNotValidException exception =
                mock(MethodArgumentNotValidException.class);

        when(exception.getBindingResult()).thenReturn(bindingResult);

        var resposta = handler.tratarValidacao(exception);

        assertEquals(400, resposta.getStatusCode().value());

        Map<String, Object> corpo = resposta.getBody();

        assertNotNull(corpo);
        assertEquals("Dados inválidos.", corpo.get("erro"));

        Map<?, ?> detalhes = (Map<?, ?>) corpo.get("detalhes");

        assertEquals("E-mail inválido.", detalhes.get("email"));
    }

    @Test
    void deveRetornar400QuandoCorpoDaRequisicaoForInvalido() {

        HttpMessageNotReadableException exception =
                mock(HttpMessageNotReadableException.class);

        var resposta = handler.tratarRequisicaoInvalida(exception);

        assertEquals(
                HttpStatus.BAD_REQUEST,
                resposta.getStatusCode()
        );

        assertNotNull(resposta.getBody());

        assertEquals(
                "Corpo da requisição inválido.",
                resposta.getBody().get("erro")
        );
    }

    @Test
    void deveRetornar404QuandoDespesaNaoForEncontrada() {

        RuntimeException exception =
                new RuntimeException("Despesa não encontrada");

        var resposta = handler.tratarErroNegocio(exception);

        assertEquals(
                HttpStatus.NOT_FOUND,
                resposta.getStatusCode()
        );

        assertNotNull(resposta.getBody());

        assertEquals(
                "Despesa não encontrada",
                resposta.getBody().get("erro")
        );
    }

    @Test
    void deveRetornar400QuandoCategoriaForIncompativel() {

        RuntimeException exception =
                new RuntimeException("Categoria incompatível");

        var resposta = handler.tratarErroNegocio(exception);

        assertEquals(
                HttpStatus.BAD_REQUEST,
                resposta.getStatusCode()
        );

        assertNotNull(resposta.getBody());

        assertEquals(
                "Categoria incompatível",
                resposta.getBody().get("erro")
        );
    }

    @Test
    void deveRetornar403QuandoAcessoForNegado() {

        AccessDeniedException exception =
                new AccessDeniedException("Acesso negado");

        var resposta = handler.tratarAcessoNegado(exception);

        assertEquals(
                HttpStatus.FORBIDDEN,
                resposta.getStatusCode()
        );
    }

    @Test
    void naoDeveExporDetalhesDeErroInterno() {

        RuntimeException exception =
                new RuntimeException("Informação interna do sistema");

        var resposta = handler.tratarErroNegocio(exception);

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                resposta.getStatusCode()
        );

        assertNotNull(resposta.getBody());

        assertEquals(
                "Ocorreu um erro interno.",
                resposta.getBody().get("erro")
        );

        assertFalse(
                resposta.getBody().toString()
                        .contains("Informação interna do sistema")
        );
    }

    @Test
    void deveRetornar500ParaExcecaoGenerica() {

        Exception exception =
                new Exception("Erro interno");

        var resposta = handler.tratarErroInterno(exception);

        assertEquals(
                HttpStatus.INTERNAL_SERVER_ERROR,
                resposta.getStatusCode()
        );

        assertNotNull(resposta.getBody());

        assertEquals(
                "Ocorreu um erro interno.",
                resposta.getBody().get("erro")
        );
    }
}
