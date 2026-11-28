package com.projetoads.guia_gastronomico.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.exception.ApiException;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;
import com.projetoads.guia_gastronomico.repository.UserRepository;
import com.projetoads.guia_gastronomico.security.AuthenticatedUser;

/** Regras de gestão de usuários (quem aparece na lista, quem pode ser promovido/rebaixado). */
@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository users;
    @InjectMocks UserService service;

    private final User master = new User(1L, "Master", "master@x.com", "h", Role.MASTER, null, null, Instant.now());
    private final User admin = new User(2L, "Admin", "admin@x.com", "h", Role.ADMIN, null, null, Instant.now());
    private final User ana = new User(3L, "Ana", "ana@x.com", "h", Role.USER, null, null, Instant.now());

    private final AuthenticatedUser asMaster = new AuthenticatedUser(1L, "master@x.com", Role.MASTER);
    private final AuthenticatedUser asAdmin = new AuthenticatedUser(2L, "admin@x.com", Role.ADMIN);

    @Test
    void adminSeesOnlyRegularUsers() {
        when(users.findAll()).thenReturn(List.of(master, admin, ana));

        List<UserResponse> list = service.list(asAdmin);

        assertThat(list).extracting(UserResponse::email).containsExactly("ana@x.com");
    }

    @Test
    void masterSeesEveryoneExceptHimself() {
        when(users.findAll()).thenReturn(List.of(master, admin, ana));

        List<UserResponse> list = service.list(asMaster);

        assertThat(list).extracting(UserResponse::email).containsExactly("admin@x.com", "ana@x.com");
    }

    @Test
    void promoteTurnsUserIntoAdmin() {
        User promoted = new User(3L, "Ana", "ana@x.com", "h", Role.ADMIN, null, null, Instant.now());
        when(users.findById(3L)).thenReturn(Optional.of(ana), Optional.of(promoted));

        UserResponse res = service.promote(3L);

        verify(users).updateRole(3L, Role.ADMIN);
        assertThat(res.role()).isEqualTo(Role.ADMIN);
    }

    @Test
    void promoteRejectsSomeoneWhoIsNotRegularUser() {
        when(users.findById(2L)).thenReturn(Optional.of(admin));

        assertThatThrownBy(() -> service.promote(2L))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(users, never()).updateRole(anyLong(), any());
    }

    @Test
    void demoteOnlyAppliesToAdminsNeverToMaster() {
        when(users.findById(1L)).thenReturn(Optional.of(master));

        assertThatThrownBy(() -> service.demote(1L))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(users, never()).updateRole(anyLong(), any());
    }

    @Test
    void demoteTurnsAdminIntoUser() {
        User demoted = new User(2L, "Admin", "admin@x.com", "h", Role.USER, null, null, Instant.now());
        when(users.findById(2L)).thenReturn(Optional.of(admin), Optional.of(demoted));

        UserResponse res = service.demote(2L);

        verify(users).updateRole(2L, Role.USER);
        assertThat(res.role()).isEqualTo(Role.USER);
    }
}
