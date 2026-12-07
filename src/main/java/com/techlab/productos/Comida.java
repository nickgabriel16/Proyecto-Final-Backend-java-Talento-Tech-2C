package com.techlab.productos;

import com.techlab.categorias.Categoria;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Subclase de Producto para alimentos y snacks.
 */
@Entity
@DiscriminatorValue("COMIDA")
public class Comida extends Producto {

    @Column(name = "fecha_vencimiento", length = 30)
    private String fechaVencimiento;

    @Column(name = "peso_gramos")
    private Integer pesoGramos;

    public Comida() {
    }

    public Comida(String nombre, String descripcion, double precio, int stock, int stockMinimo,
                  String imagenUrl, Categoria categoria, String fechaVencimiento, Integer pesoGramos) {
        super(nombre, descripcion, precio, stock, stockMinimo, imagenUrl, categoria);
        this.fechaVencimiento = fechaVencimiento;
        this.pesoGramos = pesoGramos;
    }

    @Override
    public String obtenerDetalleEspecifico() {
        String peso = pesoGramos != null ? pesoGramos + " g" : "Peso estandar";
        String vto = (fechaVencimiento != null && !fechaVencimiento.isBlank())
                ? "Vto: " + fechaVencimiento
                : "Consumo fresco";
        return String.format("Comida (%s, %s)", peso, vto);
    }

    @Override
    public String getTipoProducto() {
        return "COMIDA";
    }

    public String getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(String fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public Integer getPesoGramos() {
        return pesoGramos;
    }

    public void setPesoGramos(Integer pesoGramos) {
        this.pesoGramos = pesoGramos;
    }
}
