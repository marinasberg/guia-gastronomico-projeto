package com.projetoads.guia_gastronomico.dto;

import java.time.Instant;

/** Resposta do login: o token JWT, quando expira e os dados do usuário logado. */
public record AuthResponse(String token, Instant expiresAt, UserResponse user) {
}
