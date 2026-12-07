package com.techlab.pedidos;

import com.fasterxml.jackson.annotation.JsonValue;
import com.techlab.excepciones.ValidacionNegocioException;

/**
 * Estados posibles de un pedido en TechLab E-Commerce.
 */
public enum EstadoPedido {
    PENDIENTE("pendiente"),
    CONFIRMADO("confirmado"),
    ENVIADO("enviado"),
    ENTREGADO("entregado"),
    CANCELADO("cancelado");

    private final String etiqueta;

    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    @JsonValue
    public String getEtiqueta() {
        return etiqueta;
    }

    public static EstadoPedido desdeTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionNegocioException("El estado del pedido es obligatorio.");
        }
        String normalizado = valor.trim().toUpperCase();
        try {
            return EstadoPedido.valueOf(normalizado);
        } catch (IllegalArgumentException ex) {
            throw new ValidacionNegocioException(
                    "Estado de pedido invalido '" + valor + "'. Valores permitidos: pendiente, confirmado, enviado, entregado, cancelado."
            );
        }
    }
}
