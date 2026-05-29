package com.pe.senati.ventasbasico.model;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name = "producto")
public class Producto implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Código de barras o código interno del producto */
    @Column(name = "codigo_barras", length = 50)
    private String codigoBarras;

    @Column(nullable = false, length = 100)
    private String nombre;

    /** Precio al que se compra (costo) */
    @Column(name = "precio_costo")
    private Double precioCosto;

    /** Precio al que se vende (antes llamado "precio") */
    @Column(name = "precio_venta", nullable = false)
    private Double precio;

    @Column(nullable = false)
    private Integer stock;

    @Column(length = 512)
    private String imagen;

    /**
     * Baja lógica del producto. Si es null se considera activo (para compatibilidad
     * con BD existentes antes de agregar la columna).
     */
    @Column(name = "activo")
    private Boolean activo = true;

    // Constructor vacío
    public Producto() {
    }

    // Constructor con parámetros
    public Producto(String nombre, Double precioCosto, Double precio, Integer stock) {
        this.nombre = nombre;
        this.precioCosto = precioCosto;
        this.precio = precio;
        this.stock = stock;
    }

    public Producto(String nombre, Double precio, Integer stock) {
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
    }

    public Producto(String nombre, Double precio, Integer stock, String imagen) {
        this.nombre = nombre;
        this.precio = precio;
        this.stock = stock;
        this.imagen = imagen;
    }

    // GETTERS Y SETTERS

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Double getPrecioCosto() { return precioCosto; }
    public void setPrecioCosto(Double precioCosto) { this.precioCosto = precioCosto; }

    public Double getPrecio() { return precio; }
    public void setPrecio(Double precio) { this.precio = precio; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getImagen() { return imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }

    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }

    public boolean isActivoSafe() {
        return activo == null || Boolean.TRUE.equals(activo);
    }

    @Override
    public String toString() {
        return "Producto{id=" + id + ", nombre='" + nombre + "', precio=" + precio + ", stock=" + stock + '}';
    }
}
