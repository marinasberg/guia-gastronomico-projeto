package com.projetoads.guia_gastronomico.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.projetoads.guia_gastronomico.dao.UserDAO;
import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.exception.BadRequestException;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;
import com.projetoads.guia_gastronomico.security.AuthenticatedUser;

/** Regras de gestão de usuários (quem aparece na lista, quem pode ser promovido/rebaixado). */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserDAO userDAO;
    @InjectMocks UserService service;

    private final User master = new User(1L, "Master", "master@x.com", "h", Role.MASTER);
    private final User admin = new User(2L, "Admin", "admin@x.com", "h", Role.ADMIN);
    private final User ana = new User(3L, "Ana", "ana@x.com", "h", Role.USER);

    private final AuthenticatedUser asMaster = new AuthenticatedUser(1L, "master@x.com", Role.MASTER);
    private final AuthenticatedUser asAdmin = new AuthenticatedUser(2L, "admin@x.com", Role.ADMIN);

    @Test
    void adminSeesOnlyRegularUsers() {
        when(userDAO.findAll()).thenReturn(List.of(master, admin, ana));

        List<UserResponse> list = service.list(asAdmin);

        assertThat(list).extracting(UserResponse::getEmail).containsExactly("ana@x.com");
    }

    @Test
    void masterSeesEveryoneExceptHimself() {
        when(userDAO.findAll()).thenReturn(List.of(master, admin, ana));

        List<UserResponse> list = service.list(asMaster);

        assertThat(list).extracting(UserResponse::getEmail).containsExactly("admin@x.com", "ana@x.com");
    }

    @Test
    void promoteTurnsUserIntoAdmin() {
        User promoted = new User(3L, "Ana", "ana@x.com", "h", Role.ADMIN);
        when(userDAO.findById(3L)).thenReturn(ana, promoted);

        UserResponse res = service.promote(3L);

        verify(userDAO).updateRole(3L, Role.ADMIN);
        assertThat(res.getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    void promoteRejectsSomeoneWhoIsNotRegularUser() {
        when(userDAO.findById(2L)).thenReturn(admin);

        assertThatThrownBy(() -> service.promote(2L))
                .isInstanceOf(BadRequestException.class);
        verify(userDAO, never()).updateRole(anyLong(), any());
    }

    @Test
    void demoteOnlyAppliesToAdminsNeverToMaster() {
        when(userDAO.findById(1L)).thenReturn(master);

        assertThatThrownBy(() -> service.demote(1L))
                .isInstanceOf(BadRequestException.class);
        verify(userDAO, never()).updateRole(anyLong(), any());
    }

    @Test
    void demoteTurnsAdminIntoUser() {
        User demoted = new User(2L, "Admin", "admin@x.com", "h", Role.USER);
        when(userDAO.findById(2L)).thenReturn(admin, demoted);

        UserResponse res = service.demote(2L);

        verify(userDAO).updateRole(2L, Role.USER);
        assertThat(res.getRole()).isEqualTo(Role.USER);
    }
}
