
package com.example.demo.exception;

import com.example.demo.exception.EmailJaCadastradoException;

import java.util.HashMap;
import java.util.Map;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> tratarValidacao(
            MethodArgumentNotValidException exception) {

        Map<String, String> erros = new HashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(erro ->
                erros.put(erro.getField(), erro.getDefaultMessage())
        );

        Map<String, Object> resposta = new HashMap<>();
        resposta.put("status", 400);
        resposta.put("erro", "Dados inválidos.");
        resposta.put("detalhes", erros);

        return ResponseEntity.badRequest().body(resposta);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> tratarRequisicaoInvalida(
            HttpMessageNotReadableException exception) {

        return criarResposta(
                HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido."
        );
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> tratarErroNegocio(
            RuntimeException exception) {

        String mensagem = exception.getMessage();

        if ("Usuário não encontrado".equals(mensagem)
                || "Categoria não encontrada".equals(mensagem)
                || "Meta não encontrada.".equals(mensagem)
                || "Meta não encontrada".equals(mensagem)
                || "Receita não encontrada".equals(mensagem)
                || "Despesa não encontrada".equals(mensagem)
                || "Orçamento não encontrado.".equals(mensagem)
                || "Movimentação não encontrada".equals(mensagem)
                || "Categoria não encontrada.".equals(mensagem)
                || "Despesa não encontrada".equals(mensagem)) {
            return criarResposta(HttpStatus.NOT_FOUND, mensagem);
        }

        if ("Categoria incompatível".equals(mensagem)
                || "O orçamento deve utilizar uma categoria de despesa.".equals(mensagem)
                || "Saldo insuficiente para realizar essa retirada.".equals(mensagem)) {

            return criarResposta(HttpStatus.BAD_REQUEST, mensagem);
        }

        return criarResposta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocorreu um erro interno."
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> tratarErroInterno(
            Exception exception) {

        return criarResposta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocorreu um erro interno."
        );
    }

    private ResponseEntity<Map<String, Object>> criarResposta(
            HttpStatus status,
            String mensagem) {

        Map<String, Object> resposta = new HashMap<>();
        resposta.put("status", status.value());
        resposta.put("erro", mensagem);

        return ResponseEntity.status(status).body(resposta);
    }


    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> tratarAcessoNegado(
            AccessDeniedException exception) {

        return criarResposta(
                HttpStatus.FORBIDDEN,
                "Você não tem permissão para acessar este recurso."
        );
    }

    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<Map<String, Object>> tratarEmailDuplicado(
            EmailJaCadastradoException exception) {

        return criarResposta(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }
}
