package com.projetoads.guia_gastronomico.exception;

import java.time.Instant;
import java.util.List;

/** Formato padrão de erro devolvido pela API em JSON. */
public record ApiError(Instant timestamp, int status, String error, String message, String path, List<String> details) {

    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(Instant.now(), status, error, message, path, List.of());
    }

    /**
     * JSON escrito à mão, usado nos pontos em que o Spring MVC ainda não está
     * disponível (filtro JWT e handlers do Spring Security).
     */
    public static String json(int status, String error, String message, String path) {
        return """
                {"timestamp":"%s","status":%d,"error":"%s","message":"%s","path":"%s"}"""
                .formatted(Instant.now(), status, escape(error), escape(message), escape(path));
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
