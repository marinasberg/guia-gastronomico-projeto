package com.projetoads.guia_gastronomico.exception;

import org.springframework.http.HttpStatus;

/** Registro não existe (restaurante, avaliação, usuário, foto) → HTTP 404. */
public class NotFoundException extends ApiException {

    public NotFoundException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
