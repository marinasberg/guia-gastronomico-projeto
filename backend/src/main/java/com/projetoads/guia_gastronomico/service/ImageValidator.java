package com.projetoads.guia_gastronomico.service;

import java.io.IOException;
import java.util.Set;

import org.springframework.web.multipart.MultipartFile;

import com.projetoads.guia_gastronomico.exception.BadRequestException;

/** Validação de upload de imagem, usada tanto para foto de restaurante quanto de avaliação. */
final class ImageValidator {

    static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private ImageValidator() {
    }

    static void validate(MultipartFile f) {
        String type = f.getContentType();
        if (type == null || !ALLOWED_TYPES.contains(type.toLowerCase())) {
            throw new BadRequestException("Formato de imagem não suportado (use JPEG, PNG ou WebP)");
        }
        if (!looksLikeImage(f)) {
            throw new BadRequestException("Arquivo não é uma imagem válida");
        }
    }

    static byte[] bytes(MultipartFile f) {
        try {
            return f.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("Não foi possível ler a imagem enviada");
        }
    }

    /**
     * Olha os primeiros bytes do arquivo ("magic bytes"). O Content-Type vem do
     * navegador e pode ser forjado; a assinatura do arquivo não.
     */
    private static boolean looksLikeImage(MultipartFile f) {
        try {
            byte[] b = f.getBytes();
            if (b.length < 12) return false;
            boolean jpeg = (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8;
            boolean png = (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G';
            boolean webp = b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                    && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
            return jpeg || png || webp;
        } catch (IOException e) {
            return false;
        }
    }
}
