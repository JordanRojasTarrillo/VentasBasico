package com.pe.senati.ventasbasico.dao;

import com.pe.senati.ventasbasico.model.Usuario;
import com.pe.senati.ventasbasico.util.JPAUtil;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;

@ApplicationScoped
public class UsuarioDAO {

    public Usuario buscarPorUsername(String username) {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            List<Usuario> lista = em.createQuery(
                            "SELECT u FROM Usuario u WHERE u.username = :u",
                            Usuario.class)
                    .setParameter("u", username)
                    .getResultList();

            return lista.isEmpty() ? null : lista.get(0);

        } finally {

            em.close();

        }

    }

    public void guardar(Usuario usuario) {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            em.persist(usuario);

            em.getTransaction().commit();

        } finally {

            em.close();

        }

    }

    public long contar() {

        EntityManager em = JPAUtil.getEntityManager();

        try {

            return em.createQuery(
                            "SELECT COUNT(u) FROM Usuario u",
                            Long.class)
                    .getSingleResult();

        } finally {

            em.close();

        }

    }
}
