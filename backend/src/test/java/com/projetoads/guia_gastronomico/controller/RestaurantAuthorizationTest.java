package com.projetoads.guia_gastronomico.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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
import com.projetoads.guia_gastronomico.dto.RestaurantResponse;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;
import com.projetoads.guia_gastronomico.security.JwtService;
import com.projetoads.guia_gastronomico.service.RestaurantService;

/**
 * Garante a matriz de autorização: anônimo → 401, USER em escrita → 403, ADMIN → OK.
 * O service é mockado: aqui só interessa a camada web + segurança.
 */
@WebMvcTest(RestaurantController.class)
@Import({SecurityConfig.class, JwtService.class})
@TestPropertySource(properties = {
        "app.jwt.secret=0123456789abcdef0123456789abcdef0123456789abcdef",
        "app.jwt.expiration-minutes=60"
})
class RestaurantAuthorizationTest {

    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;
    @MockitoBean RestaurantService restaurants;

    private String token(Role role) {
        return "Bearer " + jwt.issue(new User(role == Role.ADMIN ? 1L : 2L, "n", role.name().toLowerCase() + "@x.com",
                "h", role, null, null, Instant.now())).token();
    }

    @Test
    void anonymousGetsUnauthorized() throws Exception {
        mvc.perform(get("/api/restaurants"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void invalidTokenGetsUnauthorized() throws Exception {
        mvc.perform(get("/api/restaurants").header(HttpHeaders.AUTHORIZATION, "Bearer nao.e.jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userCanListRestaurants() throws Exception {
        when(restaurants.list(null)).thenReturn(List.of());

        mvc.perform(get("/api/restaurants").header(HttpHeaders.AUTHORIZATION, token(Role.USER)))
                .andExpect(status().isOk());
    }

    @Test
    void searchTermIsPassedToService() throws Exception {
        when(restaurants.list("cantina")).thenReturn(List.of(
                new RestaurantResponse(3L, "Cantina", null, null, null, null, Instant.now(), 4.5, 2)));

        mvc.perform(get("/api/restaurants").param("q", "cantina").header(HttpHeaders.AUTHORIZATION, token(Role.USER)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Cantina"));
        verify(restaurants).list("cantina");
    }

    @Test
    void userCannotCreateRestaurant() throws Exception {
        mvc.perform(multipart("/api/restaurants").param("name", "Cantina").param("cuisine", "Italiana")
                        .header(HttpHeaders.AUTHORIZATION, token(Role.USER)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void userCannotDeleteRestaurant() throws Exception {
        mvc.perform(delete("/api/restaurants/1").header(HttpHeaders.AUTHORIZATION, token(Role.USER)))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateRestaurant() throws Exception {
        when(restaurants.create(any(), isNull(), anyLong())).thenReturn(
                new RestaurantResponse(7L, "Cantina", null, "Rua 1", "Italiana", null, Instant.now(), 0.0, 0));

        mvc.perform(multipart("/api/restaurants").param("name", "Cantina").param("address", "Rua 1")
                        .param("cuisine", "Italiana").header(HttpHeaders.AUTHORIZATION, token(Role.ADMIN)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void adminCreateWithInvalidBodyGetsBadRequest() throws Exception {
        mvc.perform(multipart("/api/restaurants").param("name", "")
                        .header(HttpHeaders.AUTHORIZATION, token(Role.ADMIN)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0]").exists());
    }
}
