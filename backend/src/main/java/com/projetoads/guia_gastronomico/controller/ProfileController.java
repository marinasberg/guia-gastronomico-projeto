package com.projetoads.guia_gastronomico.controller;

import java.time.Duration;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.projetoads.guia_gastronomico.dto.ChangePasswordRequest;
import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.model.User;
import com.projetoads.guia_gastronomico.security.CurrentUser;
import com.projetoads.guia_gastronomico.service.ProfileService;

import jakarta.validation.Valid;

/**
 * Perfil do usuário logado. O id nunca vem na URL: é sempre o do token
 * (CurrentUser), então ninguém altera o perfil de outra pessoa.
 */
@RestController
@RequestMapping("/api")
public class ProfileController {

    private final ProfileService profile;

    public ProfileController(ProfileService profile) {
        this.profile = profile;
    }

    @GetMapping("/profile")
    public UserResponse get() {
        return profile.get(CurrentUser.get().id());
    }

    /** Corpo JSON: { "name": "..." }. Só o nome é lido do objeto. */
    @PutMapping("/profile/name")
    public UserResponse updateName(@RequestBody User body) {
        return profile.updateName(CurrentUser.get().id(), body.getName());
    }

    @PutMapping("/profile/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        profile.changePassword(CurrentUser.get().id(), req);
        return ResponseEntity.noContent().build();
    }

    /** multipart/form-data: photo (JPEG/PNG/WebP). */
    @PutMapping(value = "/profile/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserResponse updatePhoto(@RequestParam MultipartFile photo) {
        return profile.updatePhoto(CurrentUser.get().id(), photo);
    }

    @DeleteMapping("/profile/photo")
    public UserResponse removePhoto() {
        return profile.removePhoto(CurrentUser.get().id());
    }

    /** Foto de perfil de qualquer usuário, para o avatar nas avaliações. */
    @GetMapping("/users/{id}/photo")
    public ResponseEntity<byte[]> photo(@PathVariable Long id) {
        User u = profile.getWithPhoto(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(u.getPhotoContentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofMinutes(10)))
                .body(u.getPhoto());
    }
}
