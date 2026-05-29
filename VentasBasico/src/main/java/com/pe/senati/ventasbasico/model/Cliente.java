package com.pe.senati.ventasbasico.model;

import jakarta.persistence.*;
import java.io.Serializable;

/**
 * Representa tanto clientes como proveedores.
 * El campo {@code tipo} distingue: "CLIENTE" o "PROVEEDOR".
 */
@Entity
@Table(name = "clientes")
public class Cliente implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 20)
    private String telefono;

    /** "CLIENTE" o "PROVEEDOR" */
    @Column(nullable = false, length = 20)
    private String tipo = "CLIENTE";

    public Cliente() {}

    public Cliente(String nombre, String telefono, String tipo) {
        this.nombre = nombre;
        this.telefono = telefono;
        this.tipo = tipo;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    @Override
    public String toString() {
        return nombre + (telefono != null && !telefono.isBlank() ? " (" + telefono + ")" : "");
    }
}
