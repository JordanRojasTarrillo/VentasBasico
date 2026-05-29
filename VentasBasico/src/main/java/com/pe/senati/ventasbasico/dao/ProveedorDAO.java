package com.pe.senati.ventasbasico.dao;

import com.pe.senati.ventasbasico.model.Proveedor;
import com.pe.senati.ventasbasico.util.JPAUtil;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;

@ApplicationScoped
public class ProveedorDAO {

    public void guardar(Proveedor p) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(p);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void actualizar(Proveedor p) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(p);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public Proveedor buscarPorId(Integer id) {
        if (id == null) return null;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Proveedor.class, id);
        } finally {
            em.close();
        }
    }

    public Proveedor buscarPorRuc(String ruc) {
        if (ruc == null || ruc.isBlank()) return null;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            List<Proveedor> r = em.createQuery(
                    "SELECT p FROM Proveedor p WHERE p.ruc = :ruc", Proveedor.class)
                    .setParameter("ruc", ruc.trim())
                    .getResultList();
            return r.isEmpty() ? null : r.get(0);
        } finally {
            em.close();
        }
    }

    /** Lista todos los proveedores activos ordenados por razón social. */
    public List<Proveedor> listarActivos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Proveedor p WHERE p.activo = true ORDER BY p.razonSocial",
                    Proveedor.class).getResultList();
        } finally {
            em.close();
        }
    }

    /** Lista todos los proveedores (activos e inactivos). */
    public List<Proveedor> listarTodos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Proveedor p ORDER BY p.razonSocial",
                    Proveedor.class).getResultList();
        } finally {
            em.close();
        }
    }

    /** Búsqueda por razón social o RUC (LIKE). */
    public List<Proveedor> buscarPorFiltro(String filtro) {
        if (filtro == null || filtro.isBlank()) return listarActivos();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String f = "%" + filtro.trim().toLowerCase() + "%";
            return em.createQuery(
                    "SELECT p FROM Proveedor p WHERE p.activo = true " +
                    "AND (LOWER(p.razonSocial) LIKE :f OR LOWER(p.ruc) LIKE :f) " +
                    "ORDER BY p.razonSocial",
                    Proveedor.class)
                    .setParameter("f", f)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** Baja lógica: establece activo = false. */
    public void desactivar(Integer id) {
        if (id == null) return;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Proveedor p = em.find(Proveedor.class, id);
            if (p != null) {
                p.setActivo(false);
                em.merge(p);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
