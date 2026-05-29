package com.pe.senati.ventasbasico.dao;

import com.pe.senati.ventasbasico.model.Compra;
import com.pe.senati.ventasbasico.util.JPAUtil;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class CompraDAO {

    public Compra guardar(Compra compra) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(compra);
            em.getTransaction().commit();
            return compra;
        } finally {
            em.close();
        }
    }

    public Compra buscarPorId(Integer id) {
        if (id == null) return null;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT c FROM Compra c " +
                    "LEFT JOIN FETCH c.proveedor " +
                    "LEFT JOIN FETCH c.detalles d " +
                    "LEFT JOIN FETCH d.producto " +
                    "WHERE c.id = :id", Compra.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        } finally {
            em.close();
        }
    }

    /** Todas las compras de un proveedor, más recientes primero. */
    public List<Compra> listarPorProveedor(Integer proveedorId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT c FROM Compra c " +
                    "LEFT JOIN FETCH c.detalles d " +
                    "LEFT JOIN FETCH d.producto " +
                    "WHERE c.proveedor.id = :pid " +
                    "ORDER BY c.fechaHora DESC", Compra.class)
                    .setParameter("pid", proveedorId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** Compras en un rango de fechas, más recientes primero. */
    public List<Compra> listarPorRango(LocalDate desde, LocalDate hasta) {
        LocalDateTime ini = desde.atStartOfDay();
        LocalDateTime fin = hasta.plusDays(1).atStartOfDay();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT c FROM Compra c " +
                    "LEFT JOIN FETCH c.proveedor " +
                    "LEFT JOIN FETCH c.detalles d " +
                    "LEFT JOIN FETCH d.producto " +
                    "WHERE c.fechaHora >= :ini AND c.fechaHora < :fin " +
                    "ORDER BY c.fechaHora DESC", Compra.class)
                    .setParameter("ini", ini)
                    .setParameter("fin", fin)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** Gasto total acumulado de un proveedor. */
    public double totalGastadoPorProveedor(Integer proveedorId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Double r = em.createQuery(
                    "SELECT SUM(c.totalCosto) FROM Compra c WHERE c.proveedor.id = :pid",
                    Double.class)
                    .setParameter("pid", proveedorId)
                    .getSingleResult();
            return r != null ? r : 0d;
        } finally {
            em.close();
        }
    }
}
