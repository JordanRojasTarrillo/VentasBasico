package com.pe.senati.ventasbasico.dao;

import com.pe.senati.ventasbasico.model.AjusteSalida;
import com.pe.senati.ventasbasico.util.JPAUtil;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class AjusteSalidaDAO {

    public AjusteSalida guardar(AjusteSalida a) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(a);
            em.getTransaction().commit();
            return a;
        } finally {
            em.close();
        }
    }

    public List<AjusteSalida> listarPorProducto(Integer productoId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT a FROM AjusteSalida a " +
                    "LEFT JOIN FETCH a.producto " +
                    "WHERE a.producto.id = :pid " +
                    "ORDER BY a.fechaHora DESC", AjusteSalida.class)
                    .setParameter("pid", productoId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<AjusteSalida> listarPorRango(LocalDate desde, LocalDate hasta) {
        LocalDateTime ini = desde.atStartOfDay();
        LocalDateTime fin = hasta.plusDays(1).atStartOfDay();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT a FROM AjusteSalida a " +
                    "LEFT JOIN FETCH a.producto " +
                    "WHERE a.fechaHora >= :ini AND a.fechaHora < :fin " +
                    "ORDER BY a.fechaHora DESC", AjusteSalida.class)
                    .setParameter("ini", ini)
                    .setParameter("fin", fin)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** Cantidad de ajustes registrados en el día indicado (para KPI del dashboard). */
    public long contarPorFecha(LocalDate fecha) {
        LocalDateTime ini = fecha.atStartOfDay();
        LocalDateTime fin = fecha.plusDays(1).atStartOfDay();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long r = em.createQuery(
                    "SELECT COUNT(a) FROM AjusteSalida a " +
                    "WHERE a.fechaHora >= :ini AND a.fechaHora < :fin",
                    Long.class)
                    .setParameter("ini", ini)
                    .setParameter("fin", fin)
                    .getSingleResult();
            return r != null ? r : 0L;
        } finally {
            em.close();
        }
    }
}
