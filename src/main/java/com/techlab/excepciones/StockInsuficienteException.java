package com.techlab.excepciones;

/**
 * Excepcion personalizada lanzada cuando se intenta solicitar o descontar
 * una cantidad mayor al stock disponible de un producto.
 */
public class StockInsuficienteException extends RuntimeException {

    private final Integer productoId;
    private final String nombreProducto;
    private final int stockDisponible;
    private final int cantidadSolicitada;

    public StockInsuficienteException(Integer productoId, String nombreProducto, int stockDisponible, int cantidadSolicitada) {
        super(String.format(
                "Stock insuficiente para '%s' (ID %d): disponible=%d, solicitado=%d",
                nombreProducto, productoId, stockDisponible, cantidadSolicitada
        ));
        this.productoId = productoId;
        this.nombreProducto = nombreProducto;
        this.stockDisponible = stockDisponible;
        this.cantidadSolicitada = cantidadSolicitada;
    }

    public StockInsuficienteException(String mensaje) {
        super(mensaje);
        this.productoId = null;
        this.nombreProducto = null;
        this.stockDisponible = 0;
        this.cantidadSolicitada = 0;
    }

    public Integer getProductoId() {
        return productoId;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public int getStockDisponible() {
        return stockDisponible;
    }

    public int getCantidadSolicitada() {
        return cantidadSolicitada;
    }
}
