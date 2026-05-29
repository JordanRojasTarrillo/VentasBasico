package com.pe.senati.ventasbasico.service;

import com.pe.senati.ventasbasico.model.AjusteSalida;
import com.pe.senati.ventasbasico.model.AjusteSalida.Motivo;
import com.pe.senati.ventasbasico.model.Producto;
import com.pe.senati.ventasbasico.util.JPAUtil;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;

/**
 * Lógica de negocio para ajustes de salida manuales (mermas, daños, pérdidas).
 * Decrementa el stock del producto en la misma transacción.
 */
@ApplicationScoped
public class AjusteService {

    /**
     * Registra un ajuste de salida:
     * 1. Valida cantidad y stock disponible.
     * 2. Decrementa el stock del producto.
     * 3. Persiste el AjusteSalida.
     * Todo en una sola transacción.
     */
    public AjusteSalida registrar(Integer productoId, int cantidad,
                                   Motivo motivo, String observacion) {

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        if (motivo == null) {
            throw new IllegalArgumentException("El motivo es obligatorio.");
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Producto producto = em.find(Producto.class, productoId);
            if (producto == null) {
                throw new IllegalArgumentException("Producto no encontrado.");
            }

            int stockActual = producto.getStock() != null ? producto.getStock() : 0;
            if (cantidad > stockActual) {
                throw new IllegalStateException(
                        "Stock insuficiente para el ajuste. Disponible: " + stockActual);
            }

            producto.setStock(stockActual - cantidad);
            em.merge(producto);

            AjusteSalida ajuste = new AjusteSalida();
            ajuste.setFechaHora(LocalDateTime.now());
            ajuste.setProducto(producto);
            ajuste.setCantidad(cantidad);
            ajuste.setMotivo(motivo);
            ajuste.setObservacion(observacion != null ? observacion.trim() : null);
            em.persist(ajuste);

            em.getTransaction().commit();
            return ajuste;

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
