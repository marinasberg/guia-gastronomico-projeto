package com.projetoads.guia_gastronomico.model;

/**
 * Foto anexada a uma avaliação (linha da tabela review_photos).
 * O campo data só é preenchido quando a foto é buscada para exibição;
 * nas listagens ele vem null para não trafegar bytes à toa.
 */
public record ReviewPhoto(
        Long id,
        Long reviewId,
        String contentType,
        int sizeBytes,
        byte[] data) {
}
