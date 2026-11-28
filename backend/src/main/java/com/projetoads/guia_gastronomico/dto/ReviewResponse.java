package com.projetoads.guia_gastronomico.dto;

import java.time.Instant;
import java.util.List;

/** Avaliação como a API devolve: inclui nome e foto do autor e a lista de fotos (só metadados + URL). */
public record ReviewResponse(
        Long id,
        Long restaurantId,
        Long userId,
        String authorName,
        String authorPhotoUrl,
        int stars,
        String comment,
        Instant createdAt,
        List<PhotoResponse> photos) {

    public record PhotoResponse(Long id, String contentType, int sizeBytes, String url) {
    }

    /** Cópia com as fotos preenchidas (o repositório devolve a lista vazia). */
    public ReviewResponse withPhotos(List<PhotoResponse> photos) {
        return new ReviewResponse(id, restaurantId, userId, authorName, authorPhotoUrl, stars, comment, createdAt, photos);
    }
}
