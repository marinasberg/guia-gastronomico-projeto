package com.projetoads.guia_gastronomico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo JSON para trocar o nome de exibição. */
public record UpdateNameRequest(@NotBlank @Size(max = 100) String name) {
}
