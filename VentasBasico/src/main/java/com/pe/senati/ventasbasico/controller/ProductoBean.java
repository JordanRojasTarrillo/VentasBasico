package com.pe.senati.ventasbasico.controller;

import com.pe.senati.ventasbasico.dao.ProductoDAO;
import com.pe.senati.ventasbasico.model.Producto;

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

@Named("productoBean")
@ViewScoped
public class ProductoBean implements Serializable {

    private Producto producto;

    private List<Producto> listaProductos;

    private String filtroTexto = "";

    private boolean modoEdicion;

    private boolean modalProductoAbierto;

    private boolean modalSoloLectura;

    private Integer compraProductoId;

    private Integer compraCantidad = 1;

    private Integer ventaProductoId;

    private Integer ventaCantidad = 1;

    private String ventaClienteNombre;

    private String ventaClienteDocumento;

    private final List<String> movimientosRecientes = new ArrayList<>();

    @Inject
    private ProductoDAO dao;

    @PostConstruct
    public void init() {
        producto = new Producto();
        listarProductos();
    }

    public void onVistaListaGet() {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (listaProductos == null) {
            listarProductos();
            return;
        }
        if (!fc.isPostback()) {
            // Al entrar por navegación (GET), asegúrate de no dejar overlays/modales abiertos
            // que bloqueen clicks e inputs.
            modalProductoAbierto = false;
            modalSoloLectura = false;
            modoEdicion = false;
            listarProductos();
        }
    }

    public void abrirModalNuevo() {
        producto = new Producto();
        modoEdicion = false;
        modalSoloLectura = false;
        modalProductoAbierto = true;
    }

    public void abrirModalEdicion(Producto p) {
        prepararEdicion(p);
        modalSoloLectura = false;
        modalProductoAbierto = true;
    }

    public void abrirModalVer(Producto p) {
        producto = new Producto();
        producto.setId(p.getId());
        producto.setNombre(p.getNombre());
        producto.setCodigoBarras(p.getCodigoBarras());
        producto.setPrecioCosto(p.getPrecioCosto());
        producto.setPrecio(p.getPrecio());
        producto.setStock(p.getStock());
        producto.setImagen(p.getImagen());
        modoEdicion = false;
        modalSoloLectura = true;
        modalProductoAbierto = true;
    }

    public void cerrarModalProducto() {
        modalProductoAbierto = false;
        producto = new Producto();
        modoEdicion = false;
        modalSoloLectura = false;
    }

    public void buscar() {
        listarProductos();
    }

    public void registrarCompra() {
        FacesContext fc = FacesContext.getCurrentInstance();
        Producto seleccionado = buscarProductoPorId(compraProductoId);
        int cantidad = compraCantidad == null ? 0 : compraCantidad;

        if (seleccionado == null) {
            agregarMensaje(fc, FacesMessage.SEVERITY_WARN, "Compra", "Seleccione un producto.");
            return;
        }
        if (cantidad <= 0) {
            agregarMensaje(fc, FacesMessage.SEVERITY_WARN, "Compra", "La cantidad debe ser mayor que cero.");
            return;
        }

        try {
            int stockActual = seleccionado.getStock() == null ? 0 : seleccionado.getStock();
            int nuevoStock = stockActual + cantidad;
            seleccionado.setStock(nuevoStock);
            dao.actualizar(seleccionado);
            registrarMovimiento("Compra", seleccionado.getNombre(), cantidad, nuevoStock);

            double precioUnitario = seleccionado.getPrecio() == null ? 0d : seleccionado.getPrecio();
            double total = precioUnitario * cantidad;
            guardarBoletaEnSesion(fc, "Proveedor / Compra", "", seleccionado.getNombre(), cantidad, precioUnitario, total);

            compraCantidad = 1;
            compraProductoId = null;
            listarProductos();

            // Redirigir directamente al PDF — el navegador lo abre en la misma pestaña
            // o el usuario puede usar Ctrl+clic para nueva pestaña
            fc.getExternalContext().redirect(
                    fc.getExternalContext().getRequestContextPath() + "/boleta.pdf");
            fc.responseComplete();
        } catch (java.io.IOException ex) {
            agregarMensaje(fc, FacesMessage.SEVERITY_ERROR, "Compra", "No se pudo abrir la boleta.");
        } catch (RuntimeException ex) {
            agregarMensaje(fc, FacesMessage.SEVERITY_ERROR, "Compra", "No se pudo registrar la compra.");
        }
    }

    public void registrarVenta() {
        FacesContext fc = FacesContext.getCurrentInstance();
        Producto seleccionado = buscarProductoPorId(ventaProductoId);
        int cantidad = ventaCantidad == null ? 0 : ventaCantidad;

        // Leer directamente de los campos del bean (vinculados por JSF)
        String clienteNombre    = ventaClienteNombre    == null ? "" : ventaClienteNombre.trim();
        String clienteDocumento = ventaClienteDocumento == null ? "" : ventaClienteDocumento.trim();

        if (seleccionado == null) {
            agregarMensaje(fc, FacesMessage.SEVERITY_WARN, "Venta", "Seleccione un producto.");
            return;
        }
        if (cantidad <= 0) {
            agregarMensaje(fc, FacesMessage.SEVERITY_WARN, "Venta", "La cantidad debe ser mayor que cero.");
            return;
        }
        if (clienteNombre.isEmpty()) {
            agregarMensaje(fc, FacesMessage.SEVERITY_WARN, "Venta", "Ingrese el nombre del cliente.");
            return;
        }
        if (clienteDocumento.isEmpty()) {
            agregarMensaje(fc, FacesMessage.SEVERITY_WARN, "Venta", "Ingrese el documento del cliente.");
            return;
        }

        int stockActual = seleccionado.getStock() == null ? 0 : seleccionado.getStock();
        if (cantidad > stockActual) {
            agregarMensaje(fc, FacesMessage.SEVERITY_ERROR, "Venta",
                    "Stock insuficiente. Disponible: " + stockActual + " uds.");
            return;
        }

        double precioUnitario = seleccionado.getPrecio() == null ? 0d : seleccionado.getPrecio();
        double total = precioUnitario * cantidad;

        try {
            int nuevoStock = stockActual - cantidad;
            seleccionado.setStock(nuevoStock);
            dao.actualizar(seleccionado);
            registrarMovimiento("Venta", seleccionado.getNombre(), cantidad, nuevoStock);
            guardarBoletaEnSesion(fc, clienteNombre, clienteDocumento,
                    seleccionado.getNombre(), cantidad, precioUnitario, total);
            ventaCantidad = 1;
            ventaProductoId = null;
            ventaClienteNombre = null;
            ventaClienteDocumento = null;
            listarProductos();
            // Redirigir directamente al PDF
            fc.getExternalContext().redirect(
                    fc.getExternalContext().getRequestContextPath() + "/boleta.pdf");
            fc.responseComplete();
        } catch (java.io.IOException ex) {
            agregarMensaje(fc, FacesMessage.SEVERITY_ERROR, "Venta", "No se pudo abrir la boleta.");
        } catch (RuntimeException ex) {
            agregarMensaje(fc, FacesMessage.SEVERITY_ERROR, "Venta", "No se pudo registrar la venta.");
        }
    }

    public void limpiarFiltro() {
        filtroTexto = "";
        listarProductos();
    }

    public void prepararEdicion(Producto p) {
        producto = new Producto();
        producto.setId(p.getId());
        producto.setNombre(p.getNombre());
        producto.setCodigoBarras(p.getCodigoBarras());
        producto.setPrecioCosto(p.getPrecioCosto());
        producto.setPrecio(p.getPrecio());
        producto.setStock(p.getStock());
        producto.setImagen(p.getImagen());
        modoEdicion = true;
    }

    public void guardarProducto() {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (modalSoloLectura) return;

        // Nota: la mayor parte de validación se hace en la vista (required + validators).
        // Aun así, dejamos validaciones defensivas para evitar inconsistencias.
        if (producto.getPrecio() != null && producto.getPrecio() < 0) {
            fc.addMessage("modPrecio", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Precio inválido", "El precio no puede ser negativo."));
            return;
        }
        if (producto.getPrecioCosto() != null && producto.getPrecioCosto() < 0) {
            fc.addMessage("modPrecioCosto", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Precio costo inválido", "El precio costo no puede ser negativo."));
            return;
        }
        if (producto.getStock() != null && producto.getStock() < 0) {
            fc.addMessage("modStock", new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Stock inválido", "El stock no puede ser negativo."));
            return;
        }

        try {
            if (producto.getActivo() == null) {
                producto.setActivo(true);
            }
            // Si llega con ID, actualizar aunque el flag modoEdicion se haya perdido por postback.
            boolean actualizar = modoEdicion || producto.getId() != null;
            if (actualizar) {
                dao.actualizar(producto);
                enviarToast("success", "Producto actualizado correctamente");
            } else {
                dao.guardar(producto);
                enviarToast("success", "Producto registrado correctamente");
            }
            producto = new Producto();
            modoEdicion = false;
            modalProductoAbierto = false;
            listarProductos();
        } catch (RuntimeException ex) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Error al guardar", "No se pudo guardar el producto. Revise datos y conexión a la base."));
        }
    }

    public void eliminarPorId() {
        FacesContext fc = FacesContext.getCurrentInstance();
        Map<String, String> pm = fc.getExternalContext().getRequestParameterMap();
        String raw = pm.get("campoIdBorrar");
        Integer id = null;
        if (raw != null && !raw.isBlank()) {
            try {
                id = Integer.valueOf(raw.trim());
            } catch (NumberFormatException ex) {
                return;
            }
        }
        if (id == null) return;

        try {
            dao.eliminarPorId(id);
            enviarToast("success", "Producto eliminado correctamente");
            listarProductos();
        } catch (RuntimeException ex) {
            fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Eliminar", "No se pudo eliminar el producto."));
        }
    }

    /** Eliminar directo desde la tabla (sin JS hidden fields). */
    public void eliminar(Integer id) {
        if (id == null) return;
        FacesContext fc = FacesContext.getCurrentInstance();
        try {
            dao.eliminarPorId(id);
            // Nota: si el producto tenía movimientos, el DAO hace baja lógica (activo=false)
            // y aun así se "quita del catálogo".
            enviarToast("success", "Producto eliminado del catálogo");
            listarProductos();
        } catch (Exception ex) {
            if (fc != null) {
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "Eliminar", ex.getMessage() != null ? ex.getMessage() : "No se pudo eliminar el producto."));
            }
        }
    }

    public void listarProductos() {
        try {
            listaProductos = dao.listarFiltrados(filtroTexto);
        } catch (RuntimeException ex) {
            listaProductos = java.util.Collections.emptyList();
            FacesContext fc = FacesContext.getCurrentInstance();
            if (fc != null) {
                fc.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "Inventario",
                        "No se pudo leer la base de datos. Verifique que MySQL esté en marcha."));
            }
        }
    }

    public String urlImagenProducto(Producto p) {
        if (p == null) return "";
        String raw = p.getImagen();
        if (raw == null || raw.isBlank()) return "";
        raw = raw.trim();
        String lower = raw.toLowerCase();
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return raw;
        }
        FacesContext fc = FacesContext.getCurrentInstance();
        if (fc == null) return raw;
        String ctx = fc.getExternalContext().getRequestContextPath();
        if (raw.startsWith("/")) return ctx + raw;
        return ctx + "/" + raw;
    }

    public boolean tieneImagen(Producto p) {
        return p != null && p.getImagen() != null && !p.getImagen().isBlank();
    }

    public String letraInicial(Producto p) {
        if (p == null || p.getNombre() == null) return "?";
        String n = p.getNombre().trim();
        if (n.isEmpty()) return "?";
        return String.valueOf(Character.toUpperCase(n.charAt(0)));
    }

    public int tonoAvatarProducto(Producto p) {
        if (p == null || p.getId() == null) return 0;
        return Math.abs(p.getId()) % 5;
    }

    public int anchoBarraStock(Producto p) {
        if (p == null || p.getStock() == null) return 0;
        int s = p.getStock();
        if (s <= 0) return 0;
        return Math.min(100, Math.max(6, s));
    }

    public int getConteoProductos() {
        return listaProductos == null ? 0 : listaProductos.size();
    }

    public int getSumaStock() {
        if (listaProductos == null) return 0;
        return listaProductos.stream().filter(p -> p.getStock() != null).mapToInt(Producto::getStock).sum();
    }

    public double getValorInventario() {
        if (listaProductos == null) return 0d;
        return listaProductos.stream()
                .filter(p -> p.getPrecio() != null && p.getStock() != null)
                .mapToDouble(p -> p.getPrecio() * p.getStock())
                .sum();
    }

    public long getProductosStockBajo() {
        if (listaProductos == null) return 0L;
        return listaProductos.stream().filter(p -> p.getStock() != null && p.getStock() < 3).count();
    }

    public List<String> getMovimientosRecientes() {
        return movimientosRecientes;
    }

    public Producto getCompraProducto() {
        return buscarProductoPorId(compraProductoId);
    }

    public Producto getVentaProducto() {
        return buscarProductoPorId(ventaProductoId);
    }

    public double getTotalCompra() {
        Producto p = getCompraProducto();
        if (p == null || p.getPrecio() == null || compraCantidad == null) {
            return 0d;
        }
        return p.getPrecio() * compraCantidad;
    }

    public double getTotalVenta() {
        Producto p = getVentaProducto();
        if (p == null || p.getPrecio() == null || ventaCantidad == null) {
            return 0d;
        }
        return p.getPrecio() * ventaCantidad;
    }

    public int getStockProyectadoCompra() {
        Producto p = getCompraProducto();
        if (p == null) {
            return 0;
        }
        int stockActual = p.getStock() == null ? 0 : p.getStock();
        int cantidad = compraCantidad == null ? 0 : compraCantidad;
        return stockActual + Math.max(cantidad, 0);
    }

    public int getStockProyectadoVenta() {
        Producto p = getVentaProducto();
        if (p == null) {
            return 0;
        }
        int stockActual = p.getStock() == null ? 0 : p.getStock();
        int cantidad = ventaCantidad == null ? 0 : ventaCantidad;
        return Math.max(0, stockActual - Math.max(cantidad, 0));
    }

    private void enviarToast(String type, String message) {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (fc != null) {
            fc.getExternalContext().getRequestMap().put("toastType", type);
            fc.getExternalContext().getRequestMap().put("toastMessage", message);
        }
    }

    private Producto buscarProductoPorId(Integer id) {
        return dao.buscarPorId(id);
    }

    private void registrarMovimiento(String tipo, String nombreProducto, int cantidad, int stockNuevo) {
        String registro = tipo + ": " + nombreProducto + " x" + cantidad + " -> stock " + stockNuevo;
        movimientosRecientes.add(0, registro);
        while (movimientosRecientes.size() > 5) {
            movimientosRecientes.remove(movimientosRecientes.size() - 1);
        }
    }

    private void guardarBoletaEnSesion(FacesContext fc, String clienteNombre, String clienteDocumento, String nombreProducto, int cantidad, double precioUnitario, double total) {
        if (fc == null) {
            return;
        }
        Map<String, Object> sessionMap = fc.getExternalContext().getSessionMap();
        sessionMap.put("boletaClienteNombre", clienteNombre);
        sessionMap.put("boletaClienteDocumento", clienteDocumento);
        sessionMap.put("boletaProducto", nombreProducto);
        sessionMap.put("boletaCantidad", cantidad);
        sessionMap.put("boletaPrecioUnitario", precioUnitario);
        sessionMap.put("boletaTotal", total);
        sessionMap.put("boletaUsuario", fc.getExternalContext().getSessionMap().getOrDefault("authUsername", "usuario"));
        sessionMap.put("boletaFecha", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
        sessionMap.put("boletaNumero", String.valueOf(System.currentTimeMillis()));
        // Limpiar clave del POS para no mezclar flujos
        sessionMap.remove("boletaFilas");
    }

    private void agregarMensaje(FacesContext fc, FacesMessage.Severity severidad, String titulo, String detalle) {
        if (fc != null) {
            fc.addMessage(null, new FacesMessage(severidad, titulo, detalle));
        }
    }

    private String obtenerParametro(FacesContext fc, String nombre) {
        if (fc == null) {
            return "";
        }
        String valor = fc.getExternalContext().getRequestParameterMap().get(nombre);
        return valor == null ? "" : valor.trim();
    }

    public boolean isModalSoloLectura() { return modalSoloLectura; }
    public void setModalSoloLectura(boolean modalSoloLectura) { this.modalSoloLectura = modalSoloLectura; }
    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }
    public List<Producto> getListaProductos() { return listaProductos; }
    public void setListaProductos(List<Producto> listaProductos) { this.listaProductos = listaProductos; }
    public String getFiltroTexto() { return filtroTexto; }
    public void setFiltroTexto(String filtroTexto) { this.filtroTexto = filtroTexto; }
    public boolean isModoEdicion() { return modoEdicion; }
    public void setModoEdicion(boolean modoEdicion) { this.modoEdicion = modoEdicion; }
    public boolean isModalProductoAbierto() { return modalProductoAbierto; }
    public void setModalProductoAbierto(boolean modalProductoAbierto) { this.modalProductoAbierto = modalProductoAbierto; }
    public Integer getCompraProductoId() { return compraProductoId; }
    public void setCompraProductoId(Integer compraProductoId) { this.compraProductoId = compraProductoId; }
    public Integer getCompraCantidad() { return compraCantidad; }
    public void setCompraCantidad(Integer compraCantidad) { this.compraCantidad = compraCantidad; }
    public Integer getVentaProductoId() { return ventaProductoId; }
    public void setVentaProductoId(Integer ventaProductoId) { this.ventaProductoId = ventaProductoId; }
    public Integer getVentaCantidad() { return ventaCantidad; }
    public void setVentaCantidad(Integer ventaCantidad) { this.ventaCantidad = ventaCantidad; }
    public String getVentaClienteNombre() { return ventaClienteNombre; }
    public void setVentaClienteNombre(String ventaClienteNombre) { this.ventaClienteNombre = ventaClienteNombre; }
    public String getVentaClienteDocumento() { return ventaClienteDocumento; }
    public void setVentaClienteDocumento(String ventaClienteDocumento) { this.ventaClienteDocumento = ventaClienteDocumento; }
}
