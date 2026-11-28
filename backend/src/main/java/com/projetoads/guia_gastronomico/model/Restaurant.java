package com.projetoads.guia_gastronomico.model;

import java.time.Instant;

/**
 * Restaurante (linha da tabela restaurants), incluindo a foto em bytes.
 * A nota média NÃO fica aqui: ela é calculada por SQL a partir das avaliações.
 */
public record Restaurant(
        Long id,
        String name,
        String description,
        String address,
        String cuisine,
        byte[] photo,
        String photoContentType,
        Long createdBy,
        Instant createdAt) {

    /** Cópia com os dados textuais alterados (records são imutáveis). */
    public Restaurant withDetails(String name, String description, String address, String cuisine) {
        return new Restaurant(id, name, description, address, cuisine, photo, photoContentType, createdBy, createdAt);
    }

    /** Cópia com outra foto (ou null/null para remover). */
    public Restaurant withPhoto(byte[] photo, String photoContentType) {
        return new Restaurant(id, name, description, address, cuisine, photo, photoContentType, createdBy, createdAt);
    }

    public boolean hasPhoto() {
        return photo != null && photo.length > 0;
    }
}
