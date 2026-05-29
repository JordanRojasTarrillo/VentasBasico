package com.pe.senati.ventasbasico.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cabecera de una compra a proveedor.
 * Al persistirse, incrementa el stock de cada producto en sus detalles.
 */
@Entity
@Table(name = "compras")
public class Compra implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "proveedor_id", nullable = false)
    private Proveedor proveedor;

    @Column(name = "total_costo", nullable = false)
    private Double totalCosto;

    @Column(length = 255)
    private String observacion;

    @OneToMany(mappedBy = "compra", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleCompra> detalles = new ArrayList<>();

    public Compra() {}

    public void agregarDetalle(DetalleCompra d) {
        d.setCompra(this);
        detalles.add(d);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Integer getId()                      { return id; }
    public void setId(Integer id)               { this.id = id; }

    public LocalDateTime getFechaHora()         { return fechaHora; }
    public void setFechaHora(LocalDateTime f)   { this.fechaHora = f; }

    public Proveedor getProveedor()             { return proveedor; }
    public void setProveedor(Proveedor p)       { this.proveedor = p; }

    public Double getTotalCosto()               { return totalCosto; }
    public void setTotalCosto(Double t)         { this.totalCosto = t; }

    public String getObservacion()              { return observacion; }
    public void setObservacion(String o)        { this.observacion = o; }

    public List<DetalleCompra> getDetalles()    { return detalles; }
    public void setDetalles(List<DetalleCompra> d) { this.detalles = d; }
}
