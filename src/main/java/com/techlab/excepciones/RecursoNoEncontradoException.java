package com.techlab.excepciones;

/**
 * Excepcion lanzada cuando no se encuentra un recurso solicitado en la base de datos.
 */
public class RecursoNoEncontradoException extends RuntimeException {

    public RecursoNoEncontradoException(String mensaje) {
        super(mensaje);
    }

    public RecursoNoEncontradoException(String recurso, Integer id) {
        super(String.format("%s con ID %d no encontrado.", recurso, id));
    }
}
