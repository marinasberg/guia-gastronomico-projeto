package com.projetoads.guia_gastronomico.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.projetoads.guia_gastronomico.dao.UserDAO;
import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.exception.BadRequestException;
import com.projetoads.guia_gastronomico.exception.NotFoundException;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;
import com.projetoads.guia_gastronomico.security.AuthenticatedUser;

/**
 * Gestão de usuários feita por ADMIN e MASTER.
 * Quem pode chamar cada operação já é barrado no SecurityConfig; aqui ficam as
 * regras que dependem dos dados (quem aparece na lista, quem pode ser promovido...).
 */
@Service
public class UserService {

    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * ADMIN enxerga só os usuários comuns; MASTER enxerga todo mundo.
     * O próprio solicitante nunca aparece (ninguém altera o próprio perfil por aqui).
     */
    public List<UserResponse> list(AuthenticatedUser requester) {
        List<UserResponse> result = new ArrayList<>();
        for (User u : userDAO.findAll()) {
            if (u.getId().equals(requester.id())) {
                continue;
            }
            if (requester.isMaster() || u.getRole() == Role.USER) {
                result.add(UserResponse.from(u));
            }
        }
        return result;
    }

    /** USER → ADMIN. Admins e o master não podem ser "promovidos" de novo. */
    public UserResponse promote(Long id) {
        User target = find(id);
        if (target.getRole() != Role.USER) {
            throw new BadRequestException("Só usuários comuns podem ser promovidos a administrador");
        }
        userDAO.updateRole(id, Role.ADMIN);
        return UserResponse.from(find(id));
    }

    /** ADMIN → USER. O MASTER nunca é rebaixado (a checagem de role cobre isso). */
    public UserResponse demote(Long id) {
        User target = find(id);
        if (target.getRole() != Role.ADMIN) {
            throw new BadRequestException("Só administradores podem ter o perfil removido");
        }
        userDAO.updateRole(id, Role.USER);
        return UserResponse.from(find(id));
    }

    private User find(Long id) {
        User user = userDAO.findById(id);
        if (user == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        return user;
    }
}
