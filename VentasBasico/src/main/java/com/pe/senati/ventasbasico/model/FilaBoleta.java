package com.pe.senati.ventasbasico.model;

import java.io.Serializable;

/**
 * DTO serializable para guardar una línea de boleta en la sesión HTTP.
 * No contiene entidades JPA, evita LazyInitializationException en el servlet.
 */
public class FilaBoleta implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nombreProducto;
    private int    cantidad;
    private double precioUnitario;
    private double subtotal;

    public FilaBoleta() {}

    public FilaBoleta(String nombreProducto, int cantidad, double precioUnitario) {
        this.nombreProducto = nombreProducto;
        this.cantidad       = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal       = precioUnitario * cantidad;
    }

    public String getNombreProducto() { return nombreProducto; }
    public int    getCantidad()       { return cantidad; }
    public double getPrecioUnitario() { return precioUnitario; }
    public double getSubtotal()       { return subtotal; }
}
