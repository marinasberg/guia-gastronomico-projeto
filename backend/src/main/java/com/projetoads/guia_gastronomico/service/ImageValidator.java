package com.projetoads.guia_gastronomico.service;

import java.io.IOException;
import java.util.Arrays;
import java.util.Set;

import org.springframework.web.multipart.MultipartFile;

import com.projetoads.guia_gastronomico.exception.BadRequestException;

/**
 * Validação de upload de imagem, usada para foto de restaurante, de avaliação e de perfil.
 *
 * Duas conferências:
 *  1. o Content-Type informado pelo navegador está na lista permitida;
 *  2. os primeiros bytes do arquivo ("assinatura" ou "magic bytes") são de imagem.
 * A segunda existe porque o Content-Type pode ser forjado; a assinatura, não.
 */
final class ImageValidator {

    static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    // Como cada formato começa (valores fixos definidos pela especificação de cada formato)
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8};
    private static final byte[] PNG  = {(byte) 0x89, 'P', 'N', 'G'};
    private static final byte[] RIFF = {'R', 'I', 'F', 'F'};   // WebP = "RIFF" + 4 bytes de tamanho + "WEBP"
    private static final byte[] WEBP = {'W', 'E', 'B', 'P'};

    private ImageValidator() {
    }

    /** Valida o arquivo e devolve seus bytes prontos para gravar no banco. */
    static byte[] read(MultipartFile f) {
        String type = f.getContentType();
        if (type == null || !ALLOWED_TYPES.contains(type.toLowerCase())) {
            throw new BadRequestException("Formato de imagem não suportado (use JPEG, PNG ou WebP)");
        }

        byte[] data;
        try {
            data = f.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("Não foi possível ler a imagem enviada");
        }

        boolean jpeg = startsWith(data, 0, JPEG);
        boolean png  = startsWith(data, 0, PNG);
        boolean webp = startsWith(data, 0, RIFF) && startsWith(data, 8, WEBP);
        if (!jpeg && !png && !webp) {
            throw new BadRequestException("Arquivo não é uma imagem válida");
        }
        return data;
    }

    /** O conteúdo de data, a partir da posição offset, começa com prefix? */
    private static boolean startsWith(byte[] data, int offset, byte[] prefix) {
        if (data.length < offset + prefix.length) {
            return false;
        }
        return Arrays.equals(data, offset, offset + prefix.length, prefix, 0, prefix.length);
    }
}
