package com.ifsp.plataforma.forum.internal.controller;

import com.ifsp.plataforma.forum.internal.dto.ForumDtos.ErroResponse;
import com.ifsp.plataforma.forum.internal.exception.ForumExceptions.*;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackages = "com.ifsp.plataforma")
public class ForumExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ResponseEntity<ErroResponse> notFound(RecursoNaoEncontradoException e) {
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(RegraNegocioException.class)
    ResponseEntity<ErroResponse> regra(RegraNegocioException e) {
        return build(HttpStatus.UNPROCESSABLE_CONTENT, e.getMessage());
    }

    @ExceptionHandler(AcessoNegadoException.class)
    ResponseEntity<ErroResponse> negado(AcessoNegadoException e) {
        return build(HttpStatus.FORBIDDEN, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErroResponse> validacao(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b).orElse("Requisicao invalida");
        return build(HttpStatus.BAD_REQUEST, msg);
    }

    private ResponseEntity<ErroResponse> build(HttpStatus s, String msg) {
        return ResponseEntity.status(s)
                .body(new ErroResponse(s.value(), s.getReasonPhrase(), msg, LocalDateTime.now()));
    }
}
