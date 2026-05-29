package com.pe.senati.ventasbasico.controller;

import com.pe.senati.ventasbasico.dao.VentaDAO;
import com.pe.senati.ventasbasico.model.Venta;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Bean para el reporte diario de caja.
 * Muestra ventas del día, total recaudado y ganancia neta.
 */
@Named("reporteBean")
@ViewScoped
public class ReporteBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDate fechaReporte;
    private List<Venta> ventasDelDia;
    private double totalDia;
    private double gananciaNeta;
    private long cantidadVentas;

    @Inject
    private VentaDAO ventaDAO;

    @PostConstruct
    public void init() {
        fechaReporte = LocalDate.now();
        cargarReporte();
    }

    public void cargarReporte() {
        if (fechaReporte == null) fechaReporte = LocalDate.now();
        ventasDelDia   = ventaDAO.listarPorFecha(fechaReporte);
        totalDia       = ventaDAO.totalDelDia(fechaReporte);
        gananciaNeta   = ventaDAO.gananciaNeta(fechaReporte);
        cantidadVentas = ventaDAO.cantidadVentasDia(fechaReporte);
    }

    public void irHoy() {
        fechaReporte = LocalDate.now();
        cargarReporte();
    }

    public void diaAnterior() {
        if (fechaReporte != null) {
            fechaReporte = fechaReporte.minusDays(1);
            cargarReporte();
        }
    }

    public void diaSiguiente() {
        if (fechaReporte != null && fechaReporte.isBefore(LocalDate.now())) {
            fechaReporte = fechaReporte.plusDays(1);
            cargarReporte();
        }
    }

    public String getFechaFormateada() {
        if (fechaReporte == null) return "";
        return fechaReporte.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    /** Formatea la hora de una venta (LocalDateTime → "HH:mm") para la vista. */
    public String formatearHora(com.pe.senati.ventasbasico.model.Venta v) {
        if (v == null || v.getFechaHora() == null) return "—";
        return v.getFechaHora().format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    /** Formatea fecha y hora completa de una venta. */
    public String formatearFechaHora(com.pe.senati.ventasbasico.model.Venta v) {
        if (v == null || v.getFechaHora() == null) return "—";
        return v.getFechaHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public boolean isHoy() {
        return LocalDate.now().equals(fechaReporte);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public LocalDate getFechaReporte() { return fechaReporte; }
    public void setFechaReporte(LocalDate fechaReporte) { this.fechaReporte = fechaReporte; }

    public List<Venta> getVentasDelDia() { return ventasDelDia; }

    public double getTotalDia() { return totalDia; }

    public double getGananciaNeta() { return gananciaNeta; }

    public long getCantidadVentas() { return cantidadVentas; }

    /** Calcula la ganancia de una venta sumando la de cada detalle. */
    public double calcularGananciaVenta(com.pe.senati.ventasbasico.model.Venta v) {
        if (v == null || v.getDetalles() == null) return 0d;
        return v.getDetalles().stream().mapToDouble(d -> d.getGanancia()).sum();
    }
}
