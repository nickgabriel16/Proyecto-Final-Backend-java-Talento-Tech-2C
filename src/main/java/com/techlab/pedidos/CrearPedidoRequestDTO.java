package com.techlab.pedidos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO para crear un pedido, siguiendo exactamente el formato:
 * { "usuarioId": 5, "itemsPedido": [{ "productoId": 10, "cantidad": 2 }] }
 */
public record CrearPedidoRequestDTO(
        @NotNull(message = "El usuarioId es obligatorio.")
        Integer usuarioId,

        @NotEmpty(message = "El pedido debe incluir al menos un producto.")
        @Valid
        List<ItemPedidoDTO> itemsPedido
) {
}
