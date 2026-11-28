package com.projetoads.guia_gastronomico.exception;

import org.springframework.http.HttpStatus;

/**
 * Única exceção de negócio do projeto. Em vez de uma classe por situação
 * (NotFound, Forbidden, Conflict...), ela carrega o status HTTP que deve ser
 * devolvido. O GlobalExceptionHandler converte para JSON.
 *
 * Os métodos estáticos são atalhos para os casos mais comuns.
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message);
    }

    public static ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }

    public static ApiException forbidden(String message) {
        return new ApiException(HttpStatus.FORBIDDEN, message);
    }

    public static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, message);
    }

    public static ApiException unauthorized(String message) {
        return new ApiException(HttpStatus.UNAUTHORIZED, message);
    }
}
