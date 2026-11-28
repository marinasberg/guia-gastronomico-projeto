package com.projetoads.guia_gastronomico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo JSON para trocar a senha: exige a senha atual para confirmar que é o dono da conta. */
public record ChangePasswordRequest(
        @NotBlank String currentPassword,
        @NotBlank @Size(min = 6, max = 72) String newPassword) {
}
