package com.pe.senati.ventasbasico.model;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 * Línea de detalle de una compra (un producto × cantidad × precio de costo).
 */
@Entity
@Table(name = "detalle_compras")
public class DetalleCompra implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "compra_id", nullable = false)
    private Compra compra;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(name = "precio_costo_unitario", nullable = false)
    private Double precioCostoUnitario;

    public DetalleCompra() {}

    public DetalleCompra(Producto producto, int cantidad, double precioCostoUnitario) {
        this.producto            = producto;
        this.cantidad            = cantidad;
        this.precioCostoUnitario = precioCostoUnitario;
    }

    public double getSubtotal() {
        return (precioCostoUnitario != null ? precioCostoUnitario : 0d)
             * (cantidad != null ? cantidad : 0);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Integer getId()                          { return id; }
    public void setId(Integer id)                   { this.id = id; }

    public Compra getCompra()                       { return compra; }
    public void setCompra(Compra c)                 { this.compra = c; }

    public Producto getProducto()                   { return producto; }
    public void setProducto(Producto p)             { this.producto = p; }

    public Integer getCantidad()                    { return cantidad; }
    public void setCantidad(Integer c)              { this.cantidad = c; }

    public Double getPrecioCostoUnitario()          { return precioCostoUnitario; }
    public void setPrecioCostoUnitario(Double p)    { this.precioCostoUnitario = p; }
}
