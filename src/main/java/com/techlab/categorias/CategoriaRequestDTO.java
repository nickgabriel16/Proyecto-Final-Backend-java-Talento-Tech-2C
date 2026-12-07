package com.techlab.categorias;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para creacion y actualizacion de categorias.
 */
public record CategoriaRequestDTO(
        @NotBlank(message = "El nombre de la categoria es obligatorio.")
        @Size(max = 80, message = "El nombre no puede superar 80 caracteres.")
        String nombre,

        @Size(max = 255, message = "La descripcion no puede superar 255 caracteres.")
        String descripcion
) {
}
