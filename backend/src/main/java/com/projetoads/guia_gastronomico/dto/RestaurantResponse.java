package com.projetoads.guia_gastronomico.dto;

import java.time.Instant;

/**
 * Restaurante como a API devolve para a tela.
 * averageStars e reviewCount são calculados pelo SQL no RestaurantRepository;
 * photoUrl é null quando o restaurante não tem foto.
 */
public record RestaurantResponse(
        Long id,
        String name,
        String description,
        String address,
        String cuisine,
        String photoUrl,
        Instant createdAt,
        double averageStars,
        long reviewCount) {
}
