package com.projetoads.guia_gastronomico.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.exception.ApiException;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;
import com.projetoads.guia_gastronomico.repository.UserRepository;
import com.projetoads.guia_gastronomico.security.AuthenticatedUser;

/**
 * Gestão de usuários feita por ADMIN e MASTER.
 * Quem pode chamar cada operação já é barrado no SecurityConfig; aqui ficam as
 * regras que dependem dos dados (quem aparece na lista, quem pode ser promovido...).
 */
@Service
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    /**
     * ADMIN enxerga só os usuários comuns; MASTER enxerga todo mundo.
     * O próprio solicitante nunca aparece (ninguém altera o próprio perfil por aqui).
     */
    public List<UserResponse> list(AuthenticatedUser requester) {
        return users.findAll().stream()
                .filter(u -> !u.id().equals(requester.id()))
                .filter(u -> requester.isMaster() || u.role() == Role.USER)
                .map(UserResponse::from)
                .toList();
    }

    /** USER → ADMIN. Admins e o master não podem ser "promovidos" de novo. */
    public UserResponse promote(Long id) {
        User target = find(id);
        if (target.role() != Role.USER) {
            throw ApiException.badRequest("Só usuários comuns podem ser promovidos a administrador");
        }
        users.updateRole(id, Role.ADMIN);
        return UserResponse.from(find(id));
    }

    /** ADMIN → USER. O MASTER nunca é rebaixado (a checagem de role cobre isso). */
    public UserResponse demote(Long id) {
        User target = find(id);
        if (target.role() != Role.ADMIN) {
            throw ApiException.badRequest("Só administradores podem ter o perfil removido");
        }
        users.updateRole(id, Role.USER);
        return UserResponse.from(find(id));
    }

    private User find(Long id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound("Usuário não encontrado"));
    }
}
