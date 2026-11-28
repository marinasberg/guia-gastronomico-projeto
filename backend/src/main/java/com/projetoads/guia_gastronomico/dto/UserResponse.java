package com.projetoads.guia_gastronomico.dto;

import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;

/** Usuário como a API devolve: nunca inclui o hash da senha nem os bytes da foto. */
public record UserResponse(Long id, String name, String email, Role role, String photoUrl) {

    public static UserResponse from(User u) {
        return new UserResponse(u.id(), u.name(), u.email(), u.role(), photoUrl(u.id(), u.hasPhoto()));
    }

    /** URL pública da foto de perfil (null quando o usuário não tem foto). */
    public static String photoUrl(Long userId, boolean hasPhoto) {
        return hasPhoto ? "/api/users/" + userId + "/photo" : null;
    }
}
