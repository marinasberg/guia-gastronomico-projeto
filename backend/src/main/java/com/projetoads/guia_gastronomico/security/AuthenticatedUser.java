package com.projetoads.guia_gastronomico.security;

import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.projetoads.guia_gastronomico.model.Role;

/**
 * Usuário autenticado, montado a partir das claims do JWT e guardado no
 * SecurityContext a cada requisição. Não vai ao banco: tudo vem do token.
 */
public record AuthenticatedUser(Long id, String email, Role role) {

    /** MASTER também é administrador: pode tudo que ADMIN pode. */
    public boolean isAdmin() {
        return role == Role.ADMIN || role == Role.MASTER;
    }

    public boolean isMaster() {
        return role == Role.MASTER;
    }

    /** O Spring Security espera o prefixo "ROLE_" para usar hasRole("ADMIN") nas regras. */
    public List<GrantedAuthority> authorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
}
