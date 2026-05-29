package com.pe.senati.ventasbasico.dao;

import com.pe.senati.ventasbasico.model.Producto;
import com.pe.senati.ventasbasico.model.DetalleCompra;
import com.pe.senati.ventasbasico.model.DetalleVenta;
import com.pe.senati.ventasbasico.model.AjusteSalida;
import com.pe.senati.ventasbasico.util.JPAUtil;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;

@ApplicationScoped
public class ProductoDAO {

    public void guardar(Producto producto) {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            em.persist(producto);

            em.getTransaction().commit();

        } finally {

            em.close();

        }

    }

    public List<Producto> listar() {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createQuery(
                    "SELECT p FROM Producto p WHERE (p.activo IS NULL OR p.activo = true) ORDER BY p.id DESC",
                    Producto.class
            ).getResultList();

        } finally {

            em.close();

        }

    }

    public List<Producto> listarFiltrados(String filtro) {

        String f = filtro == null ? "" : filtro.trim();

        if (f.isEmpty()) {
            return listar();
        }

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createQuery(
                            "SELECT p FROM Producto p "
                                    + "WHERE (p.activo IS NULL OR p.activo = true) "
                                    + "AND LOWER(p.nombre) LIKE LOWER(:f) "
                                    + "ORDER BY p.id DESC",
                            Producto.class)
                    .setParameter("f", "%" + f + "%")
                    .getResultList();

        } finally {

            em.close();

        }

    }

    public Producto buscarPorId(Integer id) {

        if (id == null) {
            return null;
        }

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.find(Producto.class, id);

        } finally {

            em.close();

        }

    }

    public void actualizar(Producto producto) {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            em.merge(producto);

            em.getTransaction().commit();

        } finally {

            em.close();

        }

    }

    public void eliminarPorId(Integer id) {

        if (id == null) {
            return;
        }

        EntityManager em = JPAUtil.getEntityManager();

        try {
            // Si el producto ya fue usado en compras/ventas/ajustes, NO lo borres físicamente:
            // haz baja lógica (activo=false) para no romper historial ni FKs.
            Long usados = em.createQuery(
                            "SELECT COUNT(d) FROM DetalleCompra d WHERE d.producto.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            usados += em.createQuery(
                            "SELECT COUNT(d) FROM DetalleVenta d WHERE d.producto.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            usados += em.createQuery(
                            "SELECT COUNT(a) FROM AjusteSalida a WHERE a.producto.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();

            if (usados != null && usados > 0) {
                desactivar(id);
                return;
            }

            em.getTransaction().begin();

            Producto ref = em.find(Producto.class, id);

            if (ref != null) {
                em.remove(ref);
            }

            em.getTransaction().commit();

        } finally {

            em.close();

        }

    }

    /** Baja lógica del producto: activo=false. */
    public void desactivar(Integer id) {
        if (id == null) return;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Producto p = em.find(Producto.class, id);
            if (p != null) {
                p.setActivo(false);
                em.merge(p);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void actualizarImagen(Integer id, String imagenRuta) {
        if (id == null) return;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Producto p = em.find(Producto.class, id);
            if (p != null) {
                p.setImagen(imagenRuta);
                em.merge(p);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    /** Busca productos cuyo código de barras coincida exactamente. */
    public List<Producto> buscarPorCodigoBarras(String codigo) {
        if (codigo == null || codigo.isBlank()) return java.util.Collections.emptyList();
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Producto p WHERE (p.activo IS NULL OR p.activo = true) AND p.codigoBarras = :c",
                    Producto.class)
                    .setParameter("c", codigo.trim())
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /** Productos con stock por debajo del mínimo indicado. */
    public List<Producto> listarStockBajo(int minimo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT p FROM Producto p WHERE (p.activo IS NULL OR p.activo = true) AND p.stock < :min ORDER BY p.stock ASC",
                    Producto.class)
                    .setParameter("min", minimo)
                    .getResultList();
        } finally {
            em.close();
        }
    }

}
