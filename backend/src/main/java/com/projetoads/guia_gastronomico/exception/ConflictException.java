package com.projetoads.guia_gastronomico.exception;

import org.springframework.http.HttpStatus;

/** Já existe (e-mail cadastrado, segunda avaliação no mesmo restaurante) → HTTP 409. */
public class ConflictException extends ApiException {

    public ConflictException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.CONFLICT;
    }
}
