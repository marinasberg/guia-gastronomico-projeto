package com.projetoads.guia_gastronomico.security;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;

/**
 * Gera e valida tokens JWT assinados com HMAC-SHA256 (biblioteca java-jwt da Auth0).
 * O token carrega: id do usuário (subject), e-mail, perfil e validade.
 */
@Service
public class JwtService {

    private static final int MIN_SECRET_BYTES = 32;

    private final Algorithm algorithm;
    private final JWTVerifier verifier;
    private final Duration expiration;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes}") long expirationMinutes) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
            throw new IllegalStateException("JWT_SECRET deve ter pelo menos " + MIN_SECRET_BYTES + " bytes");
        }
        this.algorithm = Algorithm.HMAC256(secret);
        this.verifier = JWT.require(algorithm).build();
        this.expiration = Duration.ofMinutes(expirationMinutes);
    }

    /** Token gerado + instante de expiração (devolvido ao cliente no login). */
    public record IssuedToken(String token, Instant expiresAt) {
    }

    public IssuedToken issue(User user) {
        Instant now = Instant.now();
        Instant exp = now.plus(expiration);
        String token = JWT.create()
                .withSubject(String.valueOf(user.getId()))
                .withClaim("email", user.getEmail())
                .withClaim("role", user.getRole().name())
                .withIssuedAt(now)
                .withExpiresAt(exp)
                .sign(algorithm);
        return new IssuedToken(token, exp);
    }

    /**
     * Confere assinatura e expiração e devolve o usuário contido no token.
     * Lança JWTVerificationException se o token for inválido.
     */
    public AuthenticatedUser verify(String token) {
        DecodedJWT jwt = verifier.verify(token);
        return new AuthenticatedUser(
                Long.valueOf(jwt.getSubject()),
                jwt.getClaim("email").asString(),
                Role.valueOf(jwt.getClaim("role").asString()));
    }
}
