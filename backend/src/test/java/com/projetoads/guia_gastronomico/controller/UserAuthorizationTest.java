package com.projetoads.guia_gastronomico.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.projetoads.guia_gastronomico.config.SecurityConfig;
import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;
import com.projetoads.guia_gastronomico.security.JwtService;
import com.projetoads.guia_gastronomico.service.UserService;

/** Matriz de autorização da gestão de usuários: USER → 403; ADMIN promove mas não rebaixa; MASTER faz tudo. */
@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "app.jwt.secret=0123456789abcdef0123456789abcdef0123456789abcdef",
        "app.jwt.expiration-minutes=60"
})
class UserAuthorizationTest {

    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;
    @MockitoBean UserService userService;

    private String token(Role role) {
        return "Bearer " + jwt.issue(new User(1L, "n", role.name().toLowerCase() + "@x.com", "h", role,
                null, null, Instant.now())).token();
    }

    @Test
    void regularUserCannotListUsers() throws Exception {
        mvc.perform(get("/api/users").header(HttpHeaders.AUTHORIZATION, token(Role.USER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanListAndPromote() throws Exception {
        when(userService.list(any())).thenReturn(List.of());
        when(userService.promote(5L)).thenReturn(new UserResponse(5L, "Ana", "ana@x.com", Role.ADMIN, null));

        mvc.perform(get("/api/users").header(HttpHeaders.AUTHORIZATION, token(Role.ADMIN)))
                .andExpect(status().isOk());
        mvc.perform(post("/api/users/5/promote").header(HttpHeaders.AUTHORIZATION, token(Role.ADMIN)))
                .andExpect(status().isOk());
    }

    @Test
    void adminCannotDemote() throws Exception {
        mvc.perform(post("/api/users/5/demote").header(HttpHeaders.AUTHORIZATION, token(Role.ADMIN)))
                .andExpect(status().isForbidden());
    }

    @Test
    void masterCanDemote() throws Exception {
        when(userService.demote(5L)).thenReturn(new UserResponse(5L, "Ana", "ana@x.com", Role.USER, null));

        mvc.perform(post("/api/users/5/demote").header(HttpHeaders.AUTHORIZATION, token(Role.MASTER)))
                .andExpect(status().isOk());
    }
}
