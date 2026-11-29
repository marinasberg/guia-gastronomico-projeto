package com.projetoads.guia_gastronomico.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.projetoads.guia_gastronomico.dao.UserDAO;
import com.projetoads.guia_gastronomico.dto.ChangePasswordRequest;
import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.exception.BadRequestException;
import com.projetoads.guia_gastronomico.exception.NotFoundException;
import com.projetoads.guia_gastronomico.model.User;

/** Regras do perfil do usuário logado: nome, senha e foto. */
@Service
public class ProfileService {

    private final UserDAO userDAO;
    private final PasswordEncoder encoder;

    public ProfileService(UserDAO userDAO, PasswordEncoder encoder) {
        this.userDAO = userDAO;
        this.encoder = encoder;
    }

    public UserResponse get(Long userId) {
        return UserResponse.from(find(userId));
    }

    public UserResponse updateName(Long userId, String name) {
        find(userId);
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Informe o nome");
        }
        if (name.trim().length() > 100) {
            throw new BadRequestException("Nome deve ter no máximo 100 caracteres");
        }
        userDAO.updateName(userId, name.trim());
        return get(userId);
    }

    /** Só troca se a senha atual conferir com o hash guardado. */
    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = find(userId);
        if (!encoder.matches(req.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Senha atual incorreta");
        }
        userDAO.updatePassword(userId, encoder.encode(req.getNewPassword()));
    }

    public UserResponse updatePhoto(Long userId, MultipartFile photo) {
        find(userId);
        if (photo == null || photo.isEmpty()) {
            throw new BadRequestException("Envie uma imagem");
        }
        ImageValidator.validate(photo);
        userDAO.updatePhoto(userId, ImageValidator.bytes(photo), photo.getContentType());
        return get(userId);
    }

    public UserResponse removePhoto(Long userId) {
        find(userId);
        userDAO.updatePhoto(userId, null, null);
        return get(userId);
    }

    /** Foto de qualquer usuário (exibida como avatar nas avaliações). */
    public User getWithPhoto(Long userId) {
        User user = find(userId);
        if (!user.hasPhoto()) {
            throw new NotFoundException("Usuário sem foto");
        }
        return user;
    }

    private User find(Long userId) {
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        return user;
    }
}
