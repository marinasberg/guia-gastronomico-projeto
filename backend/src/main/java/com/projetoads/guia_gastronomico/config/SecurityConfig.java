package com.projetoads.guia_gastronomico.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.projetoads.guia_gastronomico.exception.ApiError;
import com.projetoads.guia_gastronomico.security.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

/**
 * Regras de acesso por rota. Toda a autorização do projeto está concentrada aqui:
 *  - o index.html da SPA, seus assets e as rotas do React Router são públicos
 *    (a tela carrega sem token; os dados exigem token na API);
 *  - registro e login são públicos;
 *  - escrita em /api/restaurants é para ADMIN e MASTER;
 *  - listar usuários e promover a ADMIN: ADMIN e MASTER; remover ADMIN: só MASTER;
 *  - o restante de /api/** exige usuário autenticado.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // API stateless com JWT: não há sessão nem formulário, então CSRF não se aplica
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/index.html", "/login", "/register", "/admin", "/profile", "/restaurants/**",
                                 "/assets/**", "/logo.svg", "/favicon.ico", "/error").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/restaurants").hasAnyRole("ADMIN", "MASTER")
                .requestMatchers(HttpMethod.PUT, "/api/restaurants/*").hasAnyRole("ADMIN", "MASTER")
                .requestMatchers(HttpMethod.DELETE, "/api/restaurants/*").hasAnyRole("ADMIN", "MASTER")
                // Gestão de usuários
                .requestMatchers(HttpMethod.GET, "/api/users").hasAnyRole("ADMIN", "MASTER")
                .requestMatchers(HttpMethod.POST, "/api/users/*/promote").hasAnyRole("ADMIN", "MASTER")
                .requestMatchers(HttpMethod.POST, "/api/users/*/demote").hasRole("MASTER")
                .requestMatchers("/api/**").authenticated()
                .anyRequest().denyAll())
            // Respostas de erro em JSON em vez do redirect padrão para página de login
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, e) ->
                    writeJson(res, HttpStatus.UNAUTHORIZED, "Autenticação necessária", req.getRequestURI()))
                .accessDeniedHandler((req, res, e) ->
                    writeJson(res, HttpStatus.FORBIDDEN, "Acesso negado para o seu perfil", req.getRequestURI())))
            // Nosso filtro JWT roda antes do filtro padrão de usuário/senha
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** BCrypt: hash lento de propósito, com "sal" automático. Custo 12 = 2^12 iterações. */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    private static void writeJson(HttpServletResponse res, HttpStatus status, String message, String path)
            throws java.io.IOException {
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write(ApiError.json(status.value(), status.getReasonPhrase(), message, path));
    }
}
