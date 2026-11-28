package com.projetoads.guia_gastronomico.dto;

import jakarta.validation.constraints.NotBlank;

/** Corpo JSON do login. As anotações de validação são checadas pelo @Valid no controller. */
public record LoginRequest(@NotBlank String email, @NotBlank String password) {
}
