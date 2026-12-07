package com.techlab.productos;

import jakarta.validation.constraints.*;

/**
 * DTO para crear o actualizar completamente un producto.
 * Compatible con el JSON del ejemplo de flujo:
 * { nombre, descripcion, precio, categoriaId, imagenUrl, stock }
 */
public record ProductoRequestDTO(
        @NotBlank(message = "El nombre del producto es obligatorio.")
        @Size(max = 120, message = "El nombre no puede superar 120 caracteres.")
        String nombre,

        @Size(max = 500, message = "La descripcion no puede superar 500 caracteres.")
        String descripcion,

        @NotNull(message = "El precio es obligatorio.")
        @Positive(message = "El precio debe ser mayor a 0.")
        Double precio,

        @NotNull(message = "La categoriaId es obligatoria.")
        Integer categoriaId,

        @Size(max = 500, message = "La URL de imagen no puede superar 500 caracteres.")
        String imagenUrl,

        @NotNull(message = "El stock es obligatorio.")
        @Min(value = 0, message = "El stock no puede ser negativo.")
        Integer stock,

        @Min(value = 0, message = "El stock minimo no puede ser negativo.")
        Integer stockMinimo,

        String tipoProducto,
        Double volumenLitros,
        Boolean esFria,
        String fechaVencimiento,
        Integer pesoGramos
) {
}
