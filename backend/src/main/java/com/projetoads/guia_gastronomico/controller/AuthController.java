package com.projetoads.guia_gastronomico.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.projetoads.guia_gastronomico.dto.AuthResponse;
import com.projetoads.guia_gastronomico.dto.LoginRequest;
import com.projetoads.guia_gastronomico.dto.RegisterRequest;
import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.security.CurrentUser;
import com.projetoads.guia_gastronomico.service.AuthService;

import jakarta.validation.Valid;

/** Endpoints de autenticação. Registro e login são públicos; /me exige token. */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.register(req));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return auth.login(req);
    }

    /** Não é chamado pelo frontend; serve para validar um token manualmente (ex.: Postman). */
    @GetMapping("/me")
    public UserResponse me() {
        return auth.me(CurrentUser.get().id());
    }
}
