package com.techlab.productos;

/**
 * DTO de salida con la representacion completa de un producto,
 * incluyendo informacion polimorfica y bandera de stock minimo.
 */
public record ProductoResponseDTO(
        Integer id,
        String nombre,
        String descripcion,
        double precio,
        int stock,
        int stockMinimo,
        boolean bajoStock,
        String imagenUrl,
        Integer categoriaId,
        String categoriaNombre,
        String tipoProducto,
        String detalleEspecifico,
        Double volumenLitros,
        Boolean esFria,
        String fechaVencimiento,
        Integer pesoGramos
) {
    public static ProductoResponseDTO desdeEntidad(Producto producto) {
        Double volumenLitros = null;
        Boolean esFria = null;
        String fechaVencimiento = null;
        Integer pesoGramos = null;

        if (producto instanceof Bebida bebida) {
            volumenLitros = bebida.getVolumenLitros();
            esFria = bebida.getEsFria();
        } else if (producto instanceof Comida comida) {
            fechaVencimiento = comida.getFechaVencimiento();
            pesoGramos = comida.getPesoGramos();
        }

        return new ProductoResponseDTO(
                producto.getId(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getStock(),
                producto.getStockMinimo(),
                producto.estaEnStockMinimo(),
                producto.getImagenUrl(),
                producto.getCategoria() != null ? producto.getCategoria().getId() : null,
                producto.getCategoria() != null ? producto.getCategoria().getNombre() : null,
                producto.getTipoProducto(),
                producto.obtenerDetalleEspecifico(),
                volumenLitros,
                esFria,
                fechaVencimiento,
                pesoGramos
        );
    }
}
