package com.projetoads.guia_gastronomico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Campos de texto do formulário de restaurante (multipart). A foto chega separada
 * como MultipartFile. Não existe campo de nota: ela é calculada pelas avaliações.
 */
public record RestaurantRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 2000) String description,
        @Size(max = 255) String address,
        @Size(max = 60) String cuisine) {
}
