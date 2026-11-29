package com.projetoads.guia_gastronomico.exception;

import org.springframework.http.HttpStatus;

/** Dado inválido que as anotações @Valid não cobrem (nota fora de 1–5, senha atual errada, imagem falsa...) → HTTP 400. */
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
