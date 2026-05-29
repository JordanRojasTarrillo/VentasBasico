package com.pe.senati.ventasbasico.controller;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;

import java.io.Serializable;

/**
 * Controla el estado del sidebar jerárquico (módulos expandidos/colapsados).
 * Persiste durante la sesión del usuario.
 */
@Named("nav")
@SessionScoped
public class NavigationBean implements Serializable {

    private static final long serialVersionUID = 1L;

    // Estado expandido de cada módulo
    private boolean inventarioAbierto = false;
    private boolean proveedoresAbierto = false;
    private boolean ventasAbierto = false;

    // Vista activa actual
    private String vistaActiva = "dashboard";

    // ── Toggle de módulos ─────────────────────────────────────────────────────

    public void toggleInventario() {
        inventarioAbierto = !inventarioAbierto;
    }

    public void toggleProveedores() {
        proveedoresAbierto = !proveedoresAbierto;
    }

    public void toggleVentas() {
        ventasAbierto = !ventasAbierto;
    }

    // ── Helpers de CSS para la vista ──────────────────────────────────────────

    public String claseModulo(String modulo) {
        return switch (modulo) {
            case "inventario" -> inventarioAbierto ? "nav-module nav-module--open" : "nav-module";
            case "proveedores" -> proveedoresAbierto ? "nav-module nav-module--open" : "nav-module";
            case "ventas" -> ventasAbierto ? "nav-module nav-module--open" : "nav-module";
            default -> "nav-module";
        };
    }

    public String claseLink(String vista) {
        return vistaActiva != null && vistaActiva.equals(vista)
                ? "dash-nav__link dash-nav__link--active"
                : "dash-nav__link";
    }

    public void setVista(String vista) {
        this.vistaActiva = vista;
        // Auto-expandir el módulo correspondiente
        if (vista != null) {
            if (vista.startsWith("inv-")) inventarioAbierto = true;
            else if (vista.startsWith("prov-")) proveedoresAbierto = true;
            else if (vista.startsWith("venta-")) ventasAbierto = true;
        }
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public boolean isInventarioAbierto()    { return inventarioAbierto; }
    public void setInventarioAbierto(boolean b) { this.inventarioAbierto = b; }

    public boolean isProveedoresAbierto()   { return proveedoresAbierto; }
    public void setProveedoresAbierto(boolean b) { this.proveedoresAbierto = b; }

    public boolean isVentasAbierto()        { return ventasAbierto; }
    public void setVentasAbierto(boolean b) { this.ventasAbierto = b; }

    public String getVistaActiva()          { return vistaActiva; }
}
