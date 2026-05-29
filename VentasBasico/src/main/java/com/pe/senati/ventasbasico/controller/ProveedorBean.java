package com.pe.senati.ventasbasico.controller;

import com.pe.senati.ventasbasico.dao.CompraDAO;
import com.pe.senati.ventasbasico.model.Compra;
import com.pe.senati.ventasbasico.model.Proveedor;
import com.pe.senati.ventasbasico.service.ProveedorService;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Bean del Módulo Proveedores.
 * Gestiona: Directorio/CRUD y Historial de Compras por proveedor.
 */
@Named("proveedorBean")
@ViewScoped
public class ProveedorBean implements Serializable {

    private static final long serialVersionUID = 1L;

    // ── Directorio ────────────────────────────────────────────────────────────
    private List<Proveedor> listaProveedores;
    private String filtroProveedor = "";

    // Formulario nuevo/edición
    private Proveedor proveedor = new Proveedor();
    private boolean modoEdicion = false;
    private boolean modalAbierto = false;

    // ── Historial de Compras ──────────────────────────────────────────────────
    private Integer historialProveedorId;
    private List<Compra> historialCompras = new ArrayList<>();
    private double totalGastado = 0d;
    private LocalDate historialDesde = LocalDate.now().minusMonths(3);
    private LocalDate historialHasta = LocalDate.now();

    @Inject private ProveedorService proveedorService;
    @Inject private CompraDAO        compraDAO;

    @PostConstruct
    public void init() {
        cargarLista();
    }

    // ── Directorio ────────────────────────────────────────────────────────────

    public void cargarLista() {
        listaProveedores = proveedorService.buscarPorFiltro(filtroProveedor);
    }

    public void buscar() {
        cargarLista();
    }

    public void limpiarFiltro() {
        filtroProveedor = "";
        cargarLista();
    }

    public void abrirModalNuevo() {
        proveedor    = new Proveedor();
        modoEdicion  = false;
        modalAbierto = true;
    }

    public void abrirModalEdicion(Proveedor p) {
        proveedor = new Proveedor();
        proveedor.setId(p.getId());
        proveedor.setRuc(p.getRuc());
        proveedor.setRazonSocial(p.getRazonSocial());
        proveedor.setTelefono(p.getTelefono());
        proveedor.setDireccion(p.getDireccion());
        proveedor.setActivo(p.getActivo());
        modoEdicion  = true;
        modalAbierto = true;
    }

    public void cerrarModal() {
        modalAbierto = false;
        proveedor    = new Proveedor();
        modoEdicion  = false;
    }

    public void guardar() {
        FacesContext fc = FacesContext.getCurrentInstance();
        try {
            // Si llega con ID, actualizar aunque el flag modoEdicion se haya perdido por postback.
            boolean actualizar = modoEdicion || (proveedor != null && proveedor.getId() != null);
            if (actualizar) {
                proveedorService.actualizar(proveedor);
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                        "Proveedor actualizado correctamente.", null));
            } else {
                proveedorService.crear(
                        proveedor.getRuc(),
                        proveedor.getRazonSocial(),
                        proveedor.getTelefono(),
                        proveedor.getDireccion());
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                        "Proveedor registrado correctamente.", null));
            }
            cerrarModal();
            cargarLista();
        } catch (Exception e) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    e.getMessage(), null));
        }
    }

    public void desactivar(Integer id) {
        FacesContext fc = FacesContext.getCurrentInstance();
        try {
            proveedorService.desactivar(id);
            cargarLista();
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Proveedor desactivado.", null));
        } catch (Exception e) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "No se pudo desactivar el proveedor.", null));
        }
    }

    // ── Historial de Compras ──────────────────────────────────────────────────

    public void consultarHistorial() {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (historialProveedorId == null) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "Seleccione un proveedor.", null));
            return;
        }
        historialCompras = compraDAO.listarPorProveedor(historialProveedorId).stream()
                .filter(c -> !c.getFechaHora().toLocalDate().isBefore(historialDesde)
                          && !c.getFechaHora().toLocalDate().isAfter(historialHasta))
                .toList();
        totalGastado = historialCompras.stream()
                .mapToDouble(c -> c.getTotalCosto() != null ? c.getTotalCosto() : 0d)
                .sum();
    }

    public boolean isHistorialVacio() {
        return historialCompras.isEmpty();
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public List<Proveedor> getListaProveedores()        { return listaProveedores; }
    public String getFiltroProveedor()                  { return filtroProveedor; }
    public void setFiltroProveedor(String f)            { this.filtroProveedor = f; }

    public Proveedor getProveedor()                     { return proveedor; }
    public void setProveedor(Proveedor p)               { this.proveedor = p; }

    public boolean isModoEdicion()                      { return modoEdicion; }
    public boolean isModalAbierto()                     { return modalAbierto; }

    public Integer getHistorialProveedorId()            { return historialProveedorId; }
    public void setHistorialProveedorId(Integer id)     { this.historialProveedorId = id; }

    public List<Compra> getHistorialCompras()           { return historialCompras; }
    public double getTotalGastado()                     { return totalGastado; }

    public LocalDate getHistorialDesde()                { return historialDesde; }
    public void setHistorialDesde(LocalDate d)          { this.historialDesde = d; }

    public LocalDate getHistorialHasta()                { return historialHasta; }
    public void setHistorialHasta(LocalDate h)          { this.historialHasta = h; }

    public List<Proveedor> getTodosProveedores() {
        return proveedorService.listarActivos();
    }
}
