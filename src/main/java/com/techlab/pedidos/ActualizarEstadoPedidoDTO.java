package com.techlab.pedidos;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO para actualizar el estado de un pedido existente.
 */
public record ActualizarEstadoPedidoDTO(
        @NotBlank(message = "El nuevo estado es obligatorio.")
        String estado
) {
}
