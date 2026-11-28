package com.projetoads.guia_gastronomico.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.projetoads.guia_gastronomico.dto.AuthResponse;
import com.projetoads.guia_gastronomico.dto.LoginRequest;
import com.projetoads.guia_gastronomico.dto.RegisterRequest;
import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.exception.ApiException;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;
import com.projetoads.guia_gastronomico.repository.UserRepository;
import com.projetoads.guia_gastronomico.security.JwtService;

/** Cadastro, login e "quem sou eu". */
@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    /** Cria um USER comum. A senha é guardada apenas como hash BCrypt. */
    public UserResponse register(RegisterRequest req) {
        String email = req.email().toLowerCase().trim();
        if (users.existsByEmail(email)) {
            throw ApiException.conflict("E-mail já cadastrado");
        }
        User saved = users.insert(User.newUser(req.name().trim(), email, encoder.encode(req.password()), Role.USER));
        return UserResponse.from(saved);
    }

    /**
     * Busca o usuário pelo e-mail e compara a senha com o hash (encoder.matches).
     * A mensagem de erro é a mesma para "e-mail não existe" e "senha errada",
     * para não revelar quais e-mails estão cadastrados.
     */
    public AuthResponse login(LoginRequest req) {
        String email = req.email().toLowerCase().trim();
        User user = users.findByEmail(email)
                .filter(u -> encoder.matches(req.password(), u.passwordHash()))
                .orElseThrow(() -> ApiException.unauthorized("Credenciais inválidas"));
        JwtService.IssuedToken issued = jwt.issue(user);
        return new AuthResponse(issued.token(), issued.expiresAt(), UserResponse.from(user));
    }

    public UserResponse me(Long userId) {
        return users.findById(userId).map(UserResponse::from)
                .orElseThrow(() -> ApiException.notFound("Usuário não encontrado"));
    }
}
