package com.techlab.pedidos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO de respuesta con el detalle completo de un pedido y sus lineas.
 */
public record PedidoResponseDTO(
        Integer id,
        String numeroPedido,
        Integer usuarioId,
        String usuarioNombre,
        LocalDateTime fecha,
        EstadoPedido estado,
        double costoTotal,
        List<LineaPedidoResponseDTO> items
) {
    public record LineaPedidoResponseDTO(
            Integer productoId,
            String productoNombre,
            int cantidad,
            double precioUnitario,
            double subtotal
    ) {
    }

    public static PedidoResponseDTO desdeEntidad(Pedido pedido) {
        List<LineaPedidoResponseDTO> lineas = new ArrayList<>();
        for (LineaPedido item : pedido.getItems()) {
            lineas.add(new LineaPedidoResponseDTO(
                    item.getProducto().getId(),
                    item.getProducto().getNombre(),
                    item.getCantidad(),
                    item.getPrecioUnitario(),
                    item.calcularSubtotal()
            ));
        }

        String numero = String.format("PED-%05d", pedido.getId());
        return new PedidoResponseDTO(
                pedido.getId(),
                numero,
                pedido.getUsuario().getId(),
                pedido.getUsuario().getNombre(),
                pedido.getFechaCreacion(),
                pedido.getEstado(),
                pedido.getCostoTotal(),
                lineas
        );
    }
}
