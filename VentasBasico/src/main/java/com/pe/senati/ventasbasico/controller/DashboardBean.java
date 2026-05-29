package com.pe.senati.ventasbasico.controller;

import com.pe.senati.ventasbasico.service.DashboardService;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;

/**
 * Bean del Dashboard principal.
 * Expone los KPIs del día: ventas, transacciones, stock crítico y ajustes.
 */
@Named("dashboardBean")
@ViewScoped
public class DashboardBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private double totalVentasHoy;
    private long   transaccionesHoy;
    private long   productosStockCritico;
    private long   ajustesHoy;

    @Inject
    private DashboardService service;

    @PostConstruct
    public void init() {
        cargar();
    }

    public void cargar() {
        totalVentasHoy        = service.totalVentasHoy();
        transaccionesHoy      = service.transaccionesHoy();
        productosStockCritico = service.productosStockCritico();
        ajustesHoy            = service.ajustesHoy();
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public double getTotalVentasHoy()           { return totalVentasHoy; }
    public long   getTransaccionesHoy()         { return transaccionesHoy; }
    public long   getProductosStockCritico()    { return productosStockCritico; }
    public long   getAjustesHoy()               { return ajustesHoy; }
}
