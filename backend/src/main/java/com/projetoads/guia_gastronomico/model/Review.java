package com.projetoads.guia_gastronomico.model;

import java.time.Instant;

/** Avaliação de um usuário para um restaurante (linha da tabela reviews). */
public record Review(
        Long id,
        Long restaurantId,
        Long userId,
        int stars,
        String comment,
        Instant createdAt) {
}
