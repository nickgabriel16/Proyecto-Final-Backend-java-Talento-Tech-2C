package com.techlab.productos;

import com.techlab.categorias.Categoria;
import jakarta.persistence.*;

/**
 * Entidad base Producto para TechLab E-Commerce.
 * Utiliza herencia SINGLE_TABLE para soportar subclases especializadas como Bebida y Comida
 * demostrando POO, herencia y polimorfismo.
 */
@Entity
@Table(name = "productos")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_producto", discriminatorType = DiscriminatorType.STRING, length = 20)
@DiscriminatorValue("GENERAL")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false)
    private double precio;

    @Column(nullable = false)
    private int stock;

    @Column(name = "stock_minimo", nullable = false)
    private int stockMinimo = 5;

    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    public Producto() {
    }

    public Producto(String nombre, String descripcion, double precio, int stock, int stockMinimo, String imagenUrl, Categoria categoria) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.imagenUrl = imagenUrl;
        this.categoria = categoria;
    }

    /**
     * Metodo polimorfico que cada subclase puede sobrescribir para exponer
     * informacion especifica del tipo de producto.
     */
    public String obtenerDetalleEspecifico() {
        return "Producto estandar TechLab";
    }

    public String getTipoProducto() {
        return "GENERAL";
    }

    public boolean estaEnStockMinimo() {
        return this.stock <= this.stockMinimo;
    }

    public void descontarStock(int cantidad) {
        this.stock = this.stock - cantidad;
    }

    public void reponerStock(int cantidad) {
        this.stock = this.stock + cantidad;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
}
