package com.techlab.excepciones;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejador global de excepciones para traducir errores de negocio y formato
 * a respuestas HTTP claras (400 Bad Request, 404 Not Found, etc.).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<ApiError> manejarStockInsuficiente(StockInsuficienteException ex, HttpServletRequest req) {
        Map<String, String> detalles = new LinkedHashMap<>();
        detalles.put("excepcion", "StockInsuficienteException");
        if (ex.getProductoId() != null) {
            detalles.put("productoId", String.valueOf(ex.getProductoId()));
            detalles.put("stockDisponible", String.valueOf(ex.getStockDisponible()));
            detalles.put("cantidadSolicitada", String.valueOf(ex.getCantidadSolicitada()));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(HttpStatus.BAD_REQUEST.value(), "Stock insuficiente", ex.getMessage(), req.getRequestURI(), detalles)
        );
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ApiError> manejarNoEncontrado(RecursoNoEncontradoException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new ApiError(HttpStatus.NOT_FOUND.value(), "Recurso no encontrado", ex.getMessage(), req.getRequestURI())
        );
    }

    @ExceptionHandler({ValidacionNegocioException.class, IllegalArgumentException.class})
    public ResponseEntity<ApiError> manejarValidacionNegocio(RuntimeException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(HttpStatus.BAD_REQUEST.value(), "Validacion de negocio", ex.getMessage(), req.getRequestURI())
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> manejarCamposInvalidos(MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> erroresCampos = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            erroresCampos.put(error.getField(), error.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(HttpStatus.BAD_REQUEST.value(), "Datos de entrada invalidos",
                        "Revisa los campos enviados en la solicitud.", req.getRequestURI(), erroresCampos)
        );
    }

    @ExceptionHandler({NumberFormatException.class, MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ApiError> manejarErrorFormato(Exception ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new ApiError(HttpStatus.BAD_REQUEST.value(), "Formato invalido",
                        "El formato numerico o JSON enviado no es valido: " + ex.getMessage(), req.getRequestURI())
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> manejarErrorGeneral(Exception ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                new ApiError(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error interno del servidor",
                        ex.getMessage(), req.getRequestURI())
        );
    }
}
