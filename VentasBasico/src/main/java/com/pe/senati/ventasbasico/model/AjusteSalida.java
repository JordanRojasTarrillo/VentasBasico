package com.pe.senati.ventasbasico.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Salida manual de stock: merma, daño, pérdida u otro motivo.
 * Independiente de las ventas.
 */
@Entity
@Table(name = "ajustes_salida")
public class AjusteSalida implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Motivo { MERMA, DAÑO, PERDIDA, OTRO }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Motivo motivo;

    @Column(length = 255)
    private String observacion;

    public AjusteSalida() {}

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Integer getId()                      { return id; }
    public void setId(Integer id)               { this.id = id; }

    public LocalDateTime getFechaHora()         { return fechaHora; }
    public void setFechaHora(LocalDateTime f)   { this.fechaHora = f; }

    public Producto getProducto()               { return producto; }
    public void setProducto(Producto p)         { this.producto = p; }

    public Integer getCantidad()                { return cantidad; }
    public void setCantidad(Integer c)          { this.cantidad = c; }

    public Motivo getMotivo()                   { return motivo; }
    public void setMotivo(Motivo m)             { this.motivo = m; }

    public String getObservacion()              { return observacion; }
    public void setObservacion(String o)        { this.observacion = o; }
}
