package com.techlab.excepciones;

/**
 * Excepcion lanzada cuando fallan las reglas de validacion de negocio
 * (precios o cantidades invalidas, transiciones de estado incorrectas, etc.).
 */
public class ValidacionNegocioException extends RuntimeException {

    public ValidacionNegocioException(String mensaje) {
        super(mensaje);
    }
}
