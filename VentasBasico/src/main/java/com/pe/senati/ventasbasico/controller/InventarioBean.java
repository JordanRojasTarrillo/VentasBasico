package com.pe.senati.ventasbasico.controller;

import com.pe.senati.ventasbasico.dao.AjusteSalidaDAO;
import com.pe.senati.ventasbasico.dao.CompraDAO;
import com.pe.senati.ventasbasico.dao.ProductoDAO;
import com.pe.senati.ventasbasico.dao.ProveedorDAO;
import com.pe.senati.ventasbasico.model.AjusteSalida;
import com.pe.senati.ventasbasico.model.AjusteSalida.Motivo;
import com.pe.senati.ventasbasico.model.Compra;
import com.pe.senati.ventasbasico.model.Producto;
import com.pe.senati.ventasbasico.model.Proveedor;
import com.pe.senati.ventasbasico.service.AjusteService;
import com.pe.senati.ventasbasico.service.CompraService;
import com.pe.senati.ventasbasico.service.CompraService.ItemCompra;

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
 * Bean del Módulo Inventario.
 * Gestiona: Entradas/Compras, Ajustes de Salida y Control de Stock.
 */
@Named("inventarioBean")
@ViewScoped
public class InventarioBean implements Serializable {

    private static final long serialVersionUID = 1L;

    // ── Entradas / Compras ────────────────────────────────────────────────────
    private Integer proveedorSeleccionadoId;
    private List<ItemCompra> lineasCompra = new ArrayList<>();
    private Integer compraProductoId;
    private Integer compraCantidad = 1;
    private Double  compraPrecioCosto = 0.0;
    private String  compraObservacion;
    private Integer ultimaCompraId;

    // ── Ajustes de Salida ─────────────────────────────────────────────────────
    private Integer ajusteProductoId;
    private Integer ajusteCantidad = 1;
    private String  ajusteMotivo = "MERMA";
    private String  ajusteObservacion;

    // ── Control de Stock ──────────────────────────────────────────────────────
    private List<Producto> listaStock;
    private String filtroStock = "";

    // ── Historial Kardex ──────────────────────────────────────────────────────
    private Integer kardexProductoId;
    private LocalDate kardexDesde = LocalDate.now().minusDays(30);
    private LocalDate kardexHasta = LocalDate.now();
    private List<Compra> kardexCompras = new ArrayList<>();
    private List<AjusteSalida> kardexAjustes = new ArrayList<>();

    // ── Listas de apoyo ───────────────────────────────────────────────────────
    private List<Proveedor> proveedores;
    private List<Producto>  productos;

    @Inject private CompraService   compraService;
    @Inject private AjusteService   ajusteService;
    @Inject private ProveedorDAO    proveedorDAO;
    @Inject private ProductoDAO     productoDAO;
    @Inject private CompraDAO       compraDAO;
    @Inject private AjusteSalidaDAO ajusteDAO;

    @PostConstruct
    public void init() {
        proveedores = proveedorDAO.listarActivos();
        productos   = productoDAO.listar();
        listaStock  = productoDAO.listar();
    }

    // ── Entradas / Compras ────────────────────────────────────────────────────

    public void agregarLineaCompra() {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (compraProductoId == null) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "Seleccione un producto.", null));
            return;
        }
        if (compraCantidad == null || compraCantidad <= 0) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "La cantidad debe ser mayor a cero.", null));
            return;
        }
        if (compraPrecioCosto == null || compraPrecioCosto <= 0) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "El precio de costo debe ser mayor a cero.", null));
            return;
        }
        // Si ya existe el producto en la lista, sumar cantidad
        for (ItemCompra item : lineasCompra) {
            if (item.getProductoId().equals(compraProductoId)) {
                item.setCantidad(item.getCantidad() + compraCantidad);
                item.setPrecioCostoUnitario(compraPrecioCosto);
                limpiarFormCompra();
                return;
            }
        }
        lineasCompra.add(new ItemCompra(compraProductoId, compraCantidad, compraPrecioCosto));
        limpiarFormCompra();
    }

    public void quitarLineaCompra(int index) {
        if (index >= 0 && index < lineasCompra.size()) {
            lineasCompra.remove(index);
        }
    }

    public void registrarCompra() {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (proveedorSeleccionadoId == null) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "Seleccione un proveedor.", null));
            return;
        }
        if (lineasCompra.isEmpty()) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "Agregue al menos un producto a la compra.", null));
            return;
        }
        try {
            Compra c = compraService.registrar(proveedorSeleccionadoId, lineasCompra, compraObservacion);
            ultimaCompraId = c.getId();
            lineasCompra.clear();
            proveedorSeleccionadoId = null;
            compraObservacion = null;
            listaStock = productoDAO.listar();
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Compra #" + ultimaCompraId + " registrada correctamente.", null));
        } catch (Exception e) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    e.getMessage(), null));
        }
    }

    public double getTotalCompra() {
        return lineasCompra.stream().mapToDouble(i -> i.getPrecioCostoUnitario() * i.getCantidad()).sum();
    }

    public String getNombreProducto(Integer id) {
        if (id == null) return "—";
        return productos.stream()
                .filter(p -> p.getId().equals(id))
                .map(Producto::getNombre)
                .findFirst().orElse("—");
    }

    private void limpiarFormCompra() {
        compraProductoId  = null;
        compraCantidad    = 1;
        compraPrecioCosto = 0.0;
    }

    // ── Ajustes de Salida ─────────────────────────────────────────────────────

    public void registrarAjuste() {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (ajusteProductoId == null) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "Seleccione un producto.", null));
            return;
        }
        if (ajusteCantidad == null || ajusteCantidad <= 0) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "La cantidad debe ser mayor a cero.", null));
            return;
        }
        try {
            Motivo motivo = Motivo.valueOf(ajusteMotivo);
            ajusteService.registrar(ajusteProductoId, ajusteCantidad, motivo, ajusteObservacion);
            listaStock = productoDAO.listar();
            productos  = productoDAO.listar();
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Ajuste de salida registrado correctamente.", null));
            ajusteProductoId  = null;
            ajusteCantidad    = 1;
            ajusteObservacion = null;
        } catch (Exception e) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    e.getMessage(), null));
        }
    }

    // ── Control de Stock ──────────────────────────────────────────────────────

    public void buscarStock() {
        listaStock = productoDAO.listarFiltrados(filtroStock);
    }

    public void limpiarFiltroStock() {
        filtroStock = "";
        listaStock  = productoDAO.listar();
    }

    public boolean esStockCritico(Producto p) {
        return p != null && p.getStock() != null && p.getStock() < 5;
    }

    public void guardarPrecioProducto(Producto p) {
        FacesContext fc = FacesContext.getCurrentInstance();
        try {
            productoDAO.actualizar(p);
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Precio actualizado para " + p.getNombre(), null));
        } catch (Exception e) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "No se pudo actualizar el precio.", null));
        }
    }

    // ── Kardex ────────────────────────────────────────────────────────────────

    public void consultarKardex() {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (kardexProductoId == null) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_WARN,
                    "Seleccione un producto.", null));
            return;
        }
        kardexCompras  = compraDAO.listarPorRango(kardexDesde, kardexHasta).stream()
                .filter(c -> c.getDetalles().stream()
                        .anyMatch(d -> d.getProducto().getId().equals(kardexProductoId)))
                .toList();
        kardexAjustes  = ajusteDAO.listarPorProducto(kardexProductoId).stream()
                .filter(a -> !a.getFechaHora().toLocalDate().isBefore(kardexDesde)
                          && !a.getFechaHora().toLocalDate().isAfter(kardexHasta))
                .toList();
    }

    public boolean isKardexVacio() {
        return kardexCompras.isEmpty() && kardexAjustes.isEmpty();
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Integer getProveedorSeleccionadoId()             { return proveedorSeleccionadoId; }
    public void setProveedorSeleccionadoId(Integer id)      { this.proveedorSeleccionadoId = id; }

    public List<ItemCompra> getLineasCompra()               { return lineasCompra; }

    public Integer getCompraProductoId()                    { return compraProductoId; }
    public void setCompraProductoId(Integer id)             { this.compraProductoId = id; }

    public Integer getCompraCantidad()                      { return compraCantidad; }
    public void setCompraCantidad(Integer c)                { this.compraCantidad = c; }

    public Double getCompraPrecioCosto()                    { return compraPrecioCosto; }
    public void setCompraPrecioCosto(Double p)              { this.compraPrecioCosto = p; }

    public String getCompraObservacion()                    { return compraObservacion; }
    public void setCompraObservacion(String o)              { this.compraObservacion = o; }

    public Integer getUltimaCompraId()                      { return ultimaCompraId; }

    public Integer getAjusteProductoId()                    { return ajusteProductoId; }
    public void setAjusteProductoId(Integer id)             { this.ajusteProductoId = id; }

    public Integer getAjusteCantidad()                      { return ajusteCantidad; }
    public void setAjusteCantidad(Integer c)                { this.ajusteCantidad = c; }

    public String getAjusteMotivo()                         { return ajusteMotivo; }
    public void setAjusteMotivo(String m)                   { this.ajusteMotivo = m; }

    public String getAjusteObservacion()                    { return ajusteObservacion; }
    public void setAjusteObservacion(String o)              { this.ajusteObservacion = o; }

    public List<Producto> getListaStock()                   { return listaStock; }
    public String getFiltroStock()                          { return filtroStock; }
    public void setFiltroStock(String f)                    { this.filtroStock = f; }

    public Integer getKardexProductoId()                    { return kardexProductoId; }
    public void setKardexProductoId(Integer id)             { this.kardexProductoId = id; }

    public LocalDate getKardexDesde()                       { return kardexDesde; }
    public void setKardexDesde(LocalDate d)                 { this.kardexDesde = d; }

    public LocalDate getKardexHasta()                       { return kardexHasta; }
    public void setKardexHasta(LocalDate h)                 { this.kardexHasta = h; }

    public List<Compra> getKardexCompras()                  { return kardexCompras; }
    public List<AjusteSalida> getKardexAjustes()            { return kardexAjustes; }

    public List<Proveedor> getProveedores()                 { return proveedores; }
    public List<Producto>  getProductos()                   { return productos; }

    public Motivo[] getMotivos()                            { return Motivo.values(); }
}
