package com.pe.senati.ventasbasico.dao;

import com.pe.senati.ventasbasico.model.Venta;
import com.pe.senati.ventasbasico.util.JPAUtil;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class VentaDAO {

    /**
     * Persiste la venta junto con todos sus detalles (cascade ALL).
     */
    public void guardar(Venta venta) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(venta);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public Venta buscarPorId(Integer id) {
        if (id == null) return null;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Venta.class, id);
        } finally {
            em.close();
        }
    }

    /** Ventas del día indicado, ordenadas de más reciente a más antigua. */
    public List<Venta> listarPorFecha(LocalDate fecha) {
        LocalDateTime inicio = fecha.atStartOfDay();
        LocalDateTime fin    = fecha.plusDays(1).atStartOfDay();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT v FROM Venta v " +
                    "LEFT JOIN FETCH v.detalles d " +
                    "LEFT JOIN FETCH d.producto " +
                    "WHERE v.fechaHora >= :inicio AND v.fechaHora < :fin " +
                    "ORDER BY v.fechaHora DESC",
                    Venta.class)
                    .setParameter("inicio", inicio)
                    .setParameter("fin", fin)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** Total recaudado en el día. */
    public double totalDelDia(LocalDate fecha) {
        LocalDateTime inicio = fecha.atStartOfDay();
        LocalDateTime fin    = fecha.plusDays(1).atStartOfDay();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Double result = em.createQuery(
                    "SELECT SUM(v.totalPagado) FROM Venta v " +
                    "WHERE v.fechaHora >= :inicio AND v.fechaHora < :fin",
                    Double.class)
                    .setParameter("inicio", inicio)
                    .setParameter("fin", fin)
                    .getSingleResult();
            return result != null ? result : 0d;
        } finally {
            em.close();
        }
    }

    /** Ganancia neta del día: SUM((precioUnitario - precioCosto) * cantidad). */
    public double gananciaNeta(LocalDate fecha) {
        LocalDateTime inicio = fecha.atStartOfDay();
        LocalDateTime fin    = fecha.plusDays(1).atStartOfDay();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Double result = em.createQuery(
                    "SELECT SUM((d.precioUnitario - COALESCE(d.precioCosto, 0)) * d.cantidad) " +
                    "FROM DetalleVenta d JOIN d.venta v " +
                    "WHERE v.fechaHora >= :inicio AND v.fechaHora < :fin",
                    Double.class)
                    .setParameter("inicio", inicio)
                    .setParameter("fin", fin)
                    .getSingleResult();
            return result != null ? result : 0d;
        } finally {
            em.close();
        }
    }

    /** Cantidad de ventas del día. */
    public long cantidadVentasDia(LocalDate fecha) {
        LocalDateTime inicio = fecha.atStartOfDay();
        LocalDateTime fin    = fecha.plusDays(1).atStartOfDay();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long result = em.createQuery(
                    "SELECT COUNT(v) FROM Venta v " +
                    "WHERE v.fechaHora >= :inicio AND v.fechaHora < :fin",
                    Long.class)
                    .setParameter("inicio", inicio)
                    .setParameter("fin", fin)
                    .getSingleResult();
            return result != null ? result : 0L;
        } finally {
            em.close();
        }
    }
}
