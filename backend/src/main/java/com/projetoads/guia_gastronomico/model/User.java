package com.projetoads.guia_gastronomico.model;

import java.time.Instant;

/**
 * Usuário do sistema (linha da tabela users), incluindo a foto de perfil em bytes.
 * É um record simples: imutável, só carrega dados. O SQL fica no UserRepository.
 */
public record User(
        Long id,
        String name,
        String email,
        String passwordHash,
        Role role,
        byte[] photo,
        String photoContentType,
        Instant createdAt) {

    /** Monta um usuário ainda sem id (o banco gera), sem foto e com e-mail normalizado. */
    public static User newUser(String name, String email, String passwordHash, Role role) {
        return new User(null, name, email.toLowerCase().trim(), passwordHash, role, null, null, Instant.now());
    }

    public boolean hasPhoto() {
        return photo != null && photo.length > 0;
    }
}
