package com.techlab.productos;

import com.techlab.categorias.Categoria;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Subclase de Producto para bebidas (cafe, infusiones, bebidas energeticas).
 */
@Entity
@DiscriminatorValue("BEBIDA")
public class Bebida extends Producto {

    @Column(name = "volumen_litros")
    private Double volumenLitros;

    @Column(name = "es_fria")
    private Boolean esFria;

    public Bebida() {
    }

    public Bebida(String nombre, String descripcion, double precio, int stock, int stockMinimo,
                  String imagenUrl, Categoria categoria, Double volumenLitros, Boolean esFria) {
        super(nombre, descripcion, precio, stock, stockMinimo, imagenUrl, categoria);
        this.volumenLitros = volumenLitros;
        this.esFria = esFria;
    }

    @Override
    public String obtenerDetalleEspecifico() {
        String temp = Boolean.TRUE.equals(esFria) ? "Fria" : "Caliente / Ambiente";
        String vol = volumenLitros != null ? volumenLitros + " L" : "Presentacion estandar";
        return String.format("Bebida (%s, %s)", vol, temp);
    }

    @Override
    public String getTipoProducto() {
        return "BEBIDA";
    }

    public Double getVolumenLitros() {
        return volumenLitros;
    }

    public void setVolumenLitros(Double volumenLitros) {
        this.volumenLitros = volumenLitros;
    }

    public Boolean getEsFria() {
        return esFria;
    }

    public void setEsFria(Boolean esFria) {
        this.esFria = esFria;
    }
}
