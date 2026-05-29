package com.pe.senati.ventasbasico.service;

import com.pe.senati.ventasbasico.dao.AjusteSalidaDAO;
import com.pe.senati.ventasbasico.dao.ProductoDAO;
import com.pe.senati.ventasbasico.dao.VentaDAO;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDate;

/**
 * Provee los KPIs del Dashboard principal.
 */
@ApplicationScoped
public class DashboardService {

    @Inject
    private VentaDAO ventaDAO;

    @Inject
    private ProductoDAO productoDAO;

    @Inject
    private AjusteSalidaDAO ajusteDAO;

    /** Total recaudado en el día de hoy. */
    public double totalVentasHoy() {
        return ventaDAO.totalDelDia(LocalDate.now());
    }

    /** Número de transacciones de venta del día de hoy. */
    public long transaccionesHoy() {
        return ventaDAO.cantidadVentasDia(LocalDate.now());
    }

    /** Cantidad de productos con stock < 5 (stock crítico). */
    public long productosStockCritico() {
        return productoDAO.listarStockBajo(5).size();
    }

    /** Cantidad de ajustes de salida registrados hoy. */
    public long ajustesHoy() {
        return ajusteDAO.contarPorFecha(LocalDate.now());
    }
}
