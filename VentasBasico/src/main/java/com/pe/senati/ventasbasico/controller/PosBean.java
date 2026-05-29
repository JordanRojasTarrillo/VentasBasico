package com.pe.senati.ventasbasico.controller;

import com.pe.senati.ventasbasico.dao.ProductoDAO;
import com.pe.senati.ventasbasico.model.FilaBoleta;
import com.pe.senati.ventasbasico.model.Producto;
import com.pe.senati.ventasbasico.model.Venta;
import com.pe.senati.ventasbasico.service.VentaService;
import com.pe.senati.ventasbasico.service.VentaService.ItemCarrito;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Bean del Punto de Venta (POS).
 * Gestiona el carrito multi-producto, búsqueda por nombre/código de barras
 * y la finalización de la venta.
 */
@Named("posBean")
@ViewScoped
public class PosBean implements Serializable {

    private static final long serialVersionUID = 1L;

    // ── Búsqueda ──────────────────────────────────────────────────────────────
    private String busqueda = "";
    private List<Producto> resultadosBusqueda = new ArrayList<>();
    private Integer productoSeleccionadoId;
    private int cantidadAgregar = 1;

    // ── Carrito ───────────────────────────────────────────────────────────────
    private List<ItemCarrito> carrito = new ArrayList<>();
    private String clienteNombre = "";

    // ── Última venta ──────────────────────────────────────────────────────────
    private Venta ultimaVenta;
    private boolean ventaFinalizada = false;

    /**
     * URL de la boleta para abrir en nueva pestaña.
     * El JS del cliente la lee tras el postback y llama window.open.
     */
    private String boletaUrl;

    @Inject
    private ProductoDAO productoDAO;

    @Inject
    private VentaService ventaService;

    @PostConstruct
    public void init() {
        resultadosBusqueda = productoDAO.listar();
    }

    // ── Búsqueda ──────────────────────────────────────────────────────────────

    public void buscar() {
        String q = busqueda == null ? "" : busqueda.trim();
        if (q.isEmpty()) {
            resultadosBusqueda = productoDAO.listar();
            return;
        }
        List<Producto> porCodigo = productoDAO.buscarPorCodigoBarras(q);
        if (!porCodigo.isEmpty()) {
            agregarAlCarrito(porCodigo.get(0));
            busqueda = "";
            resultadosBusqueda = productoDAO.listar();
            return;
        }
        resultadosBusqueda = productoDAO.listarFiltrados(q);
    }

    public void agregarProducto(Producto p) {
        if (p == null) return;
        agregarAlCarrito(p);
    }

    private void agregarAlCarrito(Producto p) {
        agregarAlCarritoConCantidad(p, 1);
    }

    private void agregarAlCarritoConCantidad(Producto p, int cantidad) {
        for (ItemCarrito item : carrito) {
            if (item.getProductoId().equals(p.getId())) {
                item.setCantidad(item.getCantidad() + cantidad);
                return;
            }
        }
        carrito.add(new ItemCarrito(p, cantidad));
    }

    public void quitarItem(int index) {
        if (index >= 0 && index < carrito.size()) {
            carrito.remove(index);
        }
    }

    public void incrementar(int index) {
        if (index >= 0 && index < carrito.size()) {
            carrito.get(index).setCantidad(carrito.get(index).getCantidad() + 1);
        }
    }

    public void decrementar(int index) {
        if (index >= 0 && index < carrito.size()) {
            ItemCarrito item = carrito.get(index);
            if (item.getCantidad() > 1) item.setCantidad(item.getCantidad() - 1);
        }
    }

    public void limpiarCarrito() {
        carrito.clear();
        clienteNombre = "";
        ventaFinalizada = false;
        ultimaVenta = null;
        boletaUrl = null;
    }

    // ── Finalizar venta ───────────────────────────────────────────────────────

    public void finalizarVenta() {
        FacesContext fc = FacesContext.getCurrentInstance();
        boletaUrl = null;

        if (carrito.isEmpty()) {
            addMsg(FacesMessage.SEVERITY_WARN, "El carrito está vacío.");
            return;
        }

        try {
            List<ItemCarrito> snapshot = new ArrayList<>(carrito);
            String nombreCliente = clienteNombre;

            ultimaVenta = ventaService.finalizarVenta(carrito, clienteNombre);
            guardarBoletaEnSesion(fc, snapshot, nombreCliente);

            ventaFinalizada = true;
            carrito.clear();
            clienteNombre = "";
            boletaUrl = fc.getExternalContext().getRequestContextPath() + "/boleta.pdf";

            // Redirigir directamente al PDF
            fc.getExternalContext().redirect(boletaUrl);
            fc.responseComplete();

        } catch (IllegalStateException ex) {
            addMsg(FacesMessage.SEVERITY_ERROR, ex.getMessage());
        } catch (java.io.IOException ex) {
            addMsg(FacesMessage.SEVERITY_ERROR, "No se pudo abrir la boleta.");
        } catch (Exception ex) {
            addMsg(FacesMessage.SEVERITY_ERROR, "Error al procesar la venta: " + ex.getMessage());
        }
    }

    // ── Totales ───────────────────────────────────────────────────────────────

    public double getTotalCarrito() {
        return carrito.stream().mapToDouble(ItemCarrito::getSubtotal).sum();
    }

    public int getCantidadItems() {
        return carrito.stream().mapToInt(ItemCarrito::getCantidad).sum();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /**
     * Guarda en sesión solo tipos primitivos y DTOs serializables.
     * NO guarda entidades JPA para evitar LazyInitializationException en el servlet.
     */
    private void guardarBoletaEnSesion(FacesContext fc,
                                        List<ItemCarrito> snapshot,
                                        String nombreCliente) {
        if (fc == null || ultimaVenta == null) return;
        Map<String, Object> session = fc.getExternalContext().getSessionMap();

        String nombre = (nombreCliente != null && !nombreCliente.isBlank())
                ? nombreCliente.trim() : "Consumidor final";

        // Convertir carrito a lista de FilaBoleta (DTO serializable, sin JPA)
        List<FilaBoleta> filas = new ArrayList<>();
        for (ItemCarrito item : snapshot) {
            filas.add(new FilaBoleta(
                    item.getNombreProducto(),
                    item.getCantidad(),
                    item.getPrecioUnitario()
            ));
        }

        double total = snapshot.stream().mapToDouble(ItemCarrito::getSubtotal).sum();

        session.put("boletaClienteNombre",    nombre);
        session.put("boletaClienteDocumento", "");
        session.put("boletaTotal",            total);
        session.put("boletaUsuario",          fc.getExternalContext().getSessionMap()
                                                .getOrDefault("authUsername", "usuario"));
        session.put("boletaFecha",            LocalDateTime.now()
                                                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        session.put("boletaNumero",           String.valueOf(ultimaVenta.getId()));
        // DTO limpio — el servlet lo usa directamente sin JPA
        session.put("boletaFilas",            filas);
        // Limpiar clave antigua para no mezclar flujos
        session.remove("boletaDetalles");
    }

    private void addMsg(FacesMessage.Severity sev, String msg) {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (fc != null) fc.addMessage(null, new FacesMessage(sev, msg, null));
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getBusqueda() { return busqueda; }
    public void setBusqueda(String busqueda) { this.busqueda = busqueda; }

    public List<Producto> getResultadosBusqueda() { return resultadosBusqueda; }

    public Integer getProductoSeleccionadoId() { return productoSeleccionadoId; }
    public void setProductoSeleccionadoId(Integer id) { this.productoSeleccionadoId = id; }

    public int getCantidadAgregar() { return cantidadAgregar; }
    public void setCantidadAgregar(int c) { this.cantidadAgregar = c; }

    public List<ItemCarrito> getCarrito() { return carrito; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public boolean isVentaFinalizada() { return ventaFinalizada; }
    public Venta getUltimaVenta() { return ultimaVenta; }
    public String getBoletaUrl() { return boletaUrl; }
}
