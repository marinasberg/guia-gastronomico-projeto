package com.projetoads.guia_gastronomico.exception;

import org.springframework.http.HttpStatus;

/** Usuário logado, mas sem permissão para esta ação (ex.: apagar avaliação de outro) → HTTP 403. */
public class ForbiddenException extends ApiException {

    public ForbiddenException(String message) {
        super(message);
    }

    @Override
    public HttpStatus getStatus() {
        return HttpStatus.FORBIDDEN;
    }
}
