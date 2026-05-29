package com.pe.senati.ventasbasico.model;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 * Proveedor: entidad comercial que suministra productos.
 */
@Entity
@Table(name = "proveedores")
public class Proveedor implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** RUC o DNI del proveedor — único */
    @Column(nullable = false, length = 20, unique = true)
    private String ruc;

    @Column(name = "razon_social", nullable = false, length = 150)
    private String razonSocial;

    @Column(length = 20)
    private String telefono;

    @Column(length = 255)
    private String direccion;

    /** Baja lógica: false = inactivo */
    @Column(nullable = false)
    private Boolean activo = true;

    public Proveedor() {}

    public Proveedor(String ruc, String razonSocial, String telefono, String direccion) {
        this.ruc        = ruc;
        this.razonSocial = razonSocial;
        this.telefono   = telefono;
        this.direccion  = direccion;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Integer getId()                  { return id; }
    public void setId(Integer id)           { this.id = id; }

    public String getRuc()                  { return ruc; }
    public void setRuc(String ruc)          { this.ruc = ruc; }

    public String getRazonSocial()          { return razonSocial; }
    public void setRazonSocial(String r)    { this.razonSocial = r; }

    public String getTelefono()             { return telefono; }
    public void setTelefono(String t)       { this.telefono = t; }

    public String getDireccion()            { return direccion; }
    public void setDireccion(String d)      { this.direccion = d; }

    public Boolean getActivo()              { return activo; }
    public void setActivo(Boolean activo)   { this.activo = activo; }

    @Override
    public String toString() {
        return razonSocial + (ruc != null ? " (" + ruc + ")" : "");
    }
}
