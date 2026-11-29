package com.projetoads.guia_gastronomico.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.projetoads.guia_gastronomico.dao.UserDAO;
import com.projetoads.guia_gastronomico.dto.AuthResponse;
import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.exception.BadRequestException;
import com.projetoads.guia_gastronomico.exception.ConflictException;
import com.projetoads.guia_gastronomico.exception.NotFoundException;
import com.projetoads.guia_gastronomico.exception.UnauthorizedException;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;
import com.projetoads.guia_gastronomico.security.JwtService;

/** Cadastro, login e "quem sou eu". */
@Service
public class AuthService {

    private final UserDAO userDAO;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserDAO userDAO, PasswordEncoder encoder, JwtService jwt) {
        this.userDAO = userDAO;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    /**
     * Cria um USER comum a partir do que veio no formulário (name, email, password).
     * A senha é trocada pelo hash BCrypt antes de ir para o banco.
     */
    public UserResponse register(User form) {
        String email = form.getEmail().toLowerCase().trim();
        if (userDAO.existsByEmail(email)) {
            throw new ConflictException("E-mail já cadastrado");
        }
        User user = new User(null, form.getName().trim(), email, encoder.encode(form.getPassword()), Role.USER);
        userDAO.insert(user);
        return UserResponse.from(user);
    }

    /**
     * Busca o usuário pelo e-mail e compara a senha digitada com o hash (encoder.matches).
     * A mensagem de erro é a mesma para "e-mail não existe" e "senha errada",
     * para não revelar quais e-mails estão cadastrados.
     */
    public AuthResponse login(User form) {
        if (form.getEmail() == null || form.getEmail().isBlank()
                || form.getPassword() == null || form.getPassword().isBlank()) {
            throw new BadRequestException("Informe e-mail e senha");
        }
        User user = userDAO.findByEmail(form.getEmail().toLowerCase().trim());
        if (user == null || !encoder.matches(form.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Credenciais inválidas");
        }
        JwtService.IssuedToken issued = jwt.issue(user);
        return new AuthResponse(issued.token(), issued.expiresAt(), UserResponse.from(user));
    }

    public UserResponse me(Long userId) {
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        return UserResponse.from(user);
    }
}
