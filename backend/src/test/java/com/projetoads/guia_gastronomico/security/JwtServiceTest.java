package com.projetoads.guia_gastronomico.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;

/** Geração e validação de JWT, sem Spring. */
class JwtServiceTest {

    private static final String SECRET = "0123456789abcdef0123456789abcdef0123456789abcdef";

    private final JwtService jwt = new JwtService(SECRET, 60);

    @Test
    void issueAndVerifyRoundTrip() {
        User user = new User(42L, "Ana", "ana@x.com", "hash", Role.ADMIN, null, null, Instant.now());

        JwtService.IssuedToken issued = jwt.issue(user);
        AuthenticatedUser claims = jwt.verify(issued.token());

        assertThat(claims.id()).isEqualTo(42L);
        assertThat(claims.email()).isEqualTo("ana@x.com");
        assertThat(claims.role()).isEqualTo(Role.ADMIN);
        assertThat(claims.isAdmin()).isTrue();
        assertThat(issued.expiresAt()).isAfter(Instant.now());
    }

    @Test
    void rejectsTokenSignedWithAnotherSecret() {
        User user = new User(1L, "Bob", "bob@x.com", "hash", Role.USER, null, null, Instant.now());
        String foreign = new JwtService("another-secret-another-secret-another-secret", 60).issue(user).token();

        assertThatThrownBy(() -> jwt.verify(foreign)).isInstanceOf(JWTVerificationException.class);
    }

    @Test
    void rejectsExpiredToken() {
        User user = new User(1L, "Bob", "bob@x.com", "hash", Role.USER, null, null, Instant.now());
        String expired = new JwtService(SECRET, -1).issue(user).token();

        assertThatThrownBy(() -> jwt.verify(expired)).isInstanceOf(JWTVerificationException.class);
    }

    @Test
    void rejectsShortSecret() {
        assertThatThrownBy(() -> new JwtService("curta", 60)).isInstanceOf(IllegalStateException.class);
    }
}
