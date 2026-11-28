package com.projetoads.guia_gastronomico.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.projetoads.guia_gastronomico.dto.ChangePasswordRequest;
import com.projetoads.guia_gastronomico.dto.UpdateNameRequest;
import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.exception.ApiException;
import com.projetoads.guia_gastronomico.model.User;
import com.projetoads.guia_gastronomico.repository.UserRepository;

/** Regras do perfil do usuário logado: nome, senha e foto. */
@Service
public class ProfileService {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public ProfileService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public UserResponse get(Long userId) {
        return UserResponse.from(find(userId));
    }

    public UserResponse updateName(Long userId, UpdateNameRequest req) {
        find(userId);
        users.updateName(userId, req.name().trim());
        return get(userId);
    }

    /** Só troca se a senha atual conferir com o hash guardado. */
    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = find(userId);
        if (!encoder.matches(req.currentPassword(), user.passwordHash())) {
            throw ApiException.badRequest("Senha atual incorreta");
        }
        users.updatePassword(userId, encoder.encode(req.newPassword()));
    }

    public UserResponse updatePhoto(Long userId, MultipartFile photo) {
        find(userId);
        if (photo == null || photo.isEmpty()) {
            throw ApiException.badRequest("Envie uma imagem");
        }
        ImageValidator.validate(photo);
        users.updatePhoto(userId, ImageValidator.bytes(photo), photo.getContentType());
        return get(userId);
    }

    public UserResponse removePhoto(Long userId) {
        find(userId);
        users.updatePhoto(userId, null, null);
        return get(userId);
    }

    /** Foto de qualquer usuário (exibida como avatar nas avaliações). */
    public User getWithPhoto(Long userId) {
        User user = find(userId);
        if (!user.hasPhoto()) {
            throw ApiException.notFound("Usuário sem foto");
        }
        return user;
    }

    private User find(Long userId) {
        return users.findById(userId).orElseThrow(() -> ApiException.notFound("Usuário não encontrado"));
    }
}
