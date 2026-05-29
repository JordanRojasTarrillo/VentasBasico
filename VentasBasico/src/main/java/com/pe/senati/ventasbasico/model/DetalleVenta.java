package com.pe.senati.ventasbasico.model;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 * Línea de detalle de una venta (un producto × cantidad).
 */
@Entity
@Table(name = "detalle_ventas")
public class DetalleVenta implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_venta", nullable = false)
    private Venta venta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_producto", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    /** Precio de venta al momento de la transacción */
    @Column(name = "precio_unitario", nullable = false)
    private Double precioUnitario;

    /** Precio de costo al momento de la transacción (para calcular ganancia) */
    @Column(name = "precio_costo")
    private Double precioCosto;

    public DetalleVenta() {}

    public DetalleVenta(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = producto.getPrecio() != null ? producto.getPrecio() : 0d;
        this.precioCosto    = producto.getPrecioCosto() != null ? producto.getPrecioCosto() : 0d;
    }

    /** Subtotal de esta línea */
    public double getSubtotal() {
        return (precioUnitario != null ? precioUnitario : 0d) * (cantidad != null ? cantidad : 0);
    }

    /** Ganancia neta de esta línea: (precio_venta - precio_costo) × cantidad */
    public double getGanancia() {
        double costo = precioCosto != null ? precioCosto : 0d;
        double venta = precioUnitario != null ? precioUnitario : 0d;
        int    cant  = cantidad != null ? cantidad : 0;
        return (venta - costo) * cant;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Venta getVenta() { return venta; }
    public void setVenta(Venta venta) { this.venta = venta; }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }

    public Double getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(Double precioUnitario) { this.precioUnitario = precioUnitario; }

    public Double getPrecioCosto() { return precioCosto; }
    public void setPrecioCosto(Double precioCosto) { this.precioCosto = precioCosto; }
}
