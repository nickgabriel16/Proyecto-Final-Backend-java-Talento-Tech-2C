package com.techlab.usuarios;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO para creacion y actualizacion de usuarios.
 */
public record UsuarioRequestDTO(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 100)
        String nombre,

        @NotBlank(message = "El email es obligatorio.")
        @Email(message = "El email debe tener un formato valido.")
        String email,

        String rol,
        Boolean activo
) {
}
