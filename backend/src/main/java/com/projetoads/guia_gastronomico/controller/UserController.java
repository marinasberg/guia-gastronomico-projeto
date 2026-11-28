package com.projetoads.guia_gastronomico.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.security.CurrentUser;
import com.projetoads.guia_gastronomico.service.UserService;

/**
 * Gestão de usuários (aba "Usuários" do perfil).
 * Acesso: GET e promote → ADMIN/MASTER; demote → só MASTER (ver SecurityConfig).
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<UserResponse> list() {
        return userService.list(CurrentUser.get());
    }

    @PostMapping("/{id}/promote")
    public UserResponse promote(@PathVariable Long id) {
        return userService.promote(id);
    }

    @PostMapping("/{id}/demote")
    public UserResponse demote(@PathVariable Long id) {
        return userService.demote(id);
    }
}
