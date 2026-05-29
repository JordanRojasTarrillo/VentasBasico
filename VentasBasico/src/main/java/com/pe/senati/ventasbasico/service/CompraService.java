package com.pe.senati.ventasbasico.service;

import com.pe.senati.ventasbasico.dao.CompraDAO;
import com.pe.senati.ventasbasico.dao.ProductoDAO;
import com.pe.senati.ventasbasico.dao.ProveedorDAO;
import com.pe.senati.ventasbasico.model.Compra;
import com.pe.senati.ventasbasico.model.DetalleCompra;
import com.pe.senati.ventasbasico.model.Producto;
import com.pe.senati.ventasbasico.model.Proveedor;
import com.pe.senati.ventasbasico.util.JPAUtil;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Lógica de negocio para registrar compras a proveedores.
 * Incrementa el stock de cada producto en la misma transacción.
 */
@ApplicationScoped
public class CompraService {

    @Inject
    private ProveedorDAO proveedorDAO;

    @Inject
    private ProductoDAO productoDAO;

    @Inject
    private CompraDAO compraDAO;

    /**
     * DTO de línea de compra.
     */
    public static class ItemCompra implements java.io.Serializable {
        private static final long serialVersionUID = 1L;
        private Integer productoId;
        private int     cantidad;
        private double  precioCostoUnitario;

        public ItemCompra() {}
        public ItemCompra(Integer productoId, int cantidad, double precioCostoUnitario) {
            this.productoId           = productoId;
            this.cantidad             = cantidad;
            this.precioCostoUnitario  = precioCostoUnitario;
        }

        public Integer getProductoId()              { return productoId; }
        public void setProductoId(Integer id)       { this.productoId = id; }
        public int getCantidad()                    { return cantidad; }
        public void setCantidad(int c)              { this.cantidad = c; }
        public double getPrecioCostoUnitario()      { return precioCostoUnitario; }
        public void setPrecioCostoUnitario(double p){ this.precioCostoUnitario = p; }
    }

    /**
     * Registra una compra:
     * 1. Valida proveedor y líneas.
     * 2. Incrementa stock de cada producto.
     * 3. Actualiza precio de costo del producto.
     * 4. Persiste Compra + DetalleCompra en una sola transacción.
     */
    public Compra registrar(Integer proveedorId, List<ItemCompra> items, String observacion) {

        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Debe agregar al menos un producto a la compra.");
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Proveedor proveedor = em.find(Proveedor.class, proveedorId);
            if (proveedor == null) {
                throw new IllegalArgumentException("El proveedor no existe.");
            }

            Compra compra = new Compra();
            compra.setFechaHora(LocalDateTime.now());
            compra.setProveedor(proveedor);
            compra.setObservacion(observacion);

            double totalCosto = 0d;

            for (ItemCompra item : items) {
                if (item.getCantidad() <= 0) {
                    throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
                }
                if (item.getPrecioCostoUnitario() <= 0) {
                    throw new IllegalArgumentException("El precio de costo debe ser mayor a cero.");
                }

                Producto producto = em.find(Producto.class, item.getProductoId());
                if (producto == null) {
                    throw new IllegalArgumentException("Producto no encontrado: ID " + item.getProductoId());
                }

                // Incrementar stock
                int stockActual = producto.getStock() != null ? producto.getStock() : 0;
                producto.setStock(stockActual + item.getCantidad());

                // Actualizar precio de costo
                producto.setPrecioCosto(item.getPrecioCostoUnitario());
                em.merge(producto);

                DetalleCompra detalle = new DetalleCompra(
                        producto, item.getCantidad(), item.getPrecioCostoUnitario());
                compra.agregarDetalle(detalle);
                totalCosto += detalle.getSubtotal();
            }

            compra.setTotalCosto(totalCosto);
            em.persist(compra);
            em.getTransaction().commit();
            return compra;

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
