package com.techlab.excepciones;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Estructura uniforme de respuesta de error para la API REST.
 */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String mensaje,
        String ruta,
        Map<String, String> detalles
) {
    public ApiError(int status, String error, String mensaje, String ruta) {
        this(LocalDateTime.now(), status, error, mensaje, ruta, null);
    }

    public ApiError(int status, String error, String mensaje, String ruta, Map<String, String> detalles) {
        this(LocalDateTime.now(), status, error, mensaje, ruta, detalles);
    }
}
