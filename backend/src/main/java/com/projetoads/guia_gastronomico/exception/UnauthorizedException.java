package com.projetoads.guia_gastronomico.exception;

import org.springframework.http.HttpStatus;

/** Credenciais inválidas no login → HTTP 401. */
public class UnauthorizedException extends ApiException {

    public UnauthorizedException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.UNAUTHORIZED;
    }
}
