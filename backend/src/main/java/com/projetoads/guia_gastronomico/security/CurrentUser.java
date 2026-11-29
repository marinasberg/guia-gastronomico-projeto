package com.projetoads.guia_gastronomico.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.projetoads.guia_gastronomico.exception.UnauthorizedException;

/** Atalho para pegar o usuário logado (colocado no contexto pelo JwtAuthenticationFilter). */
public final class CurrentUser {

    private CurrentUser() {
    }

    public static AuthenticatedUser get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthenticatedUser user) {
            return user;
        }
        throw new UnauthorizedException("Usuário não autenticado");
    }
}
