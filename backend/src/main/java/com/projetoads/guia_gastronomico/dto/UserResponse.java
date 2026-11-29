package com.projetoads.guia_gastronomico.dto;

import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;

/**
 * DTO (Data Transfer Object): o usuário no formato em que a API devolve.
 *
 * Existe para que a senha (hash) e os bytes da foto, que estão no model User,
 * nunca saiam no JSON. No lugar da foto vai só a URL para buscá-la.
 */
public class UserResponse {

    private Long id;
    private String name;
    private String email;
    private Role role;
    private String photoUrl;

    public UserResponse() {
    }

    public UserResponse(Long id, String name, String email, Role role, String photoUrl) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.photoUrl = photoUrl;
    }

    /** Converte o model em DTO, deixando a senha e a foto de fora. */
    public static UserResponse from(User u) {
        String photoUrl = u.hasPhoto() ? "/api/users/" + u.getId() + "/photo" : null;
        return new UserResponse(u.getId(), u.getName(), u.getEmail(), u.getRole(), photoUrl);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }
}
