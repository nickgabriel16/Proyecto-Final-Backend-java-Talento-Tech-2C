package com.techlab.productos;

/**
 * DTO para actualizacion parcial de producto (ej. precio, stock o stockMinimo).
 */
public record ProductoPatchDTO(
        String nombre,
        String descripcion,
        Double precio,
        Integer stock,
        Integer stockMinimo,
        Integer categoriaId,
        String imagenUrl
) {
}
