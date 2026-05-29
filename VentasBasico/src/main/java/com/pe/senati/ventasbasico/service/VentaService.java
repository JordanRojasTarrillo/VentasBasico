package com.pe.senati.ventasbasico.service;

import com.pe.senati.ventasbasico.dao.ProductoDAO;
import com.pe.senati.ventasbasico.dao.VentaDAO;
import com.pe.senati.ventasbasico.model.DetalleVenta;
import com.pe.senati.ventasbasico.model.Producto;
import com.pe.senati.ventasbasico.model.Venta;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Lógica de negocio para el Punto de Venta.
 * Valida stock, descuenta inventario y persiste la venta con sus detalles.
 */
@ApplicationScoped
public class VentaService {

    @Inject
    private VentaDAO ventaDAO;

    @Inject
    private ProductoDAO productoDAO;

    /**
     * Finaliza una venta:
     * 1. Valida que haya stock suficiente para cada ítem.
     * 2. Descuenta el stock de cada producto.
     * 3. Persiste la Venta + DetalleVenta en la base de datos.
     *
     * @param items         lista de ítems del carrito
     * @param clienteNombre nombre libre del cliente
     * @return la Venta persistida con su ID asignado
     * @throws IllegalStateException si algún producto no tiene stock suficiente
     */
    public Venta finalizarVenta(List<ItemCarrito> items, String clienteNombre) {

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }

        // 1. Validar stock
        for (ItemCarrito item : items) {
            Producto p = productoDAO.buscarPorId(item.getProductoId());
            if (p == null) {
                throw new IllegalStateException("Producto no encontrado: ID " + item.getProductoId());
            }
            int stockActual = p.getStock() != null ? p.getStock() : 0;
            if (item.getCantidad() > stockActual) {
                throw new IllegalStateException(
                        "Stock insuficiente para \"" + p.getNombre() + "\". " +
                        "Disponible: " + stockActual + ", solicitado: " + item.getCantidad());
            }
        }

        // 2. Construir la venta
        Venta venta = new Venta();
        venta.setFechaHora(LocalDateTime.now());
        venta.setClienteNombre(clienteNombre != null ? clienteNombre.trim() : "Consumidor final");

        double total = 0d;

        for (ItemCarrito item : items) {
            Producto p = productoDAO.buscarPorId(item.getProductoId());

            // Descontar stock
            int nuevoStock = (p.getStock() != null ? p.getStock() : 0) - item.getCantidad();
            p.setStock(nuevoStock);
            productoDAO.actualizar(p);

            // Crear detalle
            DetalleVenta detalle = new DetalleVenta(p, item.getCantidad());
            venta.agregarDetalle(detalle);
            total += detalle.getSubtotal();
        }

        venta.setTotalPagado(total);

        // 3. Persistir
        ventaDAO.guardar(venta);

        return venta;
    }

    // ── DTO interno del carrito ───────────────────────────────────────────────

    public static class ItemCarrito implements java.io.Serializable {

        private static final long serialVersionUID = 1L;

        private Integer productoId;
        private String  nombreProducto;
        private int     cantidad;
        private double  precioUnitario;
        private double  precioCosto;

        public ItemCarrito() {}

        public ItemCarrito(Producto p, int cantidad) {
            this.productoId      = p.getId();
            this.nombreProducto  = p.getNombre();
            this.cantidad        = cantidad;
            this.precioUnitario  = p.getPrecio()      != null ? p.getPrecio()      : 0d;
            this.precioCosto     = p.getPrecioCosto()  != null ? p.getPrecioCosto() : 0d;
        }

        public double getSubtotal() {
            return precioUnitario * cantidad;
        }

        public Integer getProductoId()     { return productoId; }
        public void setProductoId(Integer productoId) { this.productoId = productoId; }

        public String getNombreProducto()  { return nombreProducto; }
        public void setNombreProducto(String n) { this.nombreProducto = n; }

        public int getCantidad()           { return cantidad; }
        public void setCantidad(int c)     { this.cantidad = c; }

        public double getPrecioUnitario()  { return precioUnitario; }
        public void setPrecioUnitario(double p) { this.precioUnitario = p; }

        public double getPrecioCosto()     { return precioCosto; }
        public void setPrecioCosto(double p) { this.precioCosto = p; }
    }
}
