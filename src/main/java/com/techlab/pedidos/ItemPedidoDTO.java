package com.techlab.pedidos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Item individual dentro de la solicitud de creacion de pedido.
 */
public record ItemPedidoDTO(
        @NotNull(message = "El productoId es obligatorio.")
        Integer productoId,

        @NotNull(message = "La cantidad es obligatoria.")
        @Min(value = 1, message = "La cantidad debe ser al menos 1.")
        Integer cantidad
) {
}
