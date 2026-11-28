package com.projetoads.guia_gastronomico.security;

import java.io.IOException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.projetoads.guia_gastronomico.exception.ApiError;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro executado uma vez por requisição, ANTES dos controllers.
 *
 * SOBRESCRITA (override): OncePerRequestFilter é uma classe abstrata do Spring que
 * já cuida de "rodar só uma vez por request". Nós só precisamos sobrescrever
 * doFilterInternal com a nossa lógica: ler o header Authorization, validar o JWT
 * e registrar o usuário no SecurityContext.
 *
 * Sem header, a requisição segue anônima e as regras do SecurityConfig decidem
 * (rota pública → passa; rota protegida → 401).
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER = "Bearer ";

    private final JwtService jwtService;

    public JwtAuthenticationFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER)) {
            chain.doFilter(request, response);
            return;
        }

        try {
            AuthenticatedUser user = jwtService.verify(header.substring(BEARER.length()).trim());
            var auth = new UsernamePasswordAuthenticationToken(user, null, user.authorities());
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch (JWTVerificationException | IllegalArgumentException ex) {
            // Token presente porém inválido/expirado: encerra aqui com 401 em JSON
            SecurityContextHolder.clearContext();
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(ApiError.json(401, "Unauthorized", "Token inválido ou expirado",
                    request.getRequestURI()));
            return;
        }

        chain.doFilter(request, response);
    }
}
