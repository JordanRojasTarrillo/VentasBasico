package com.pe.senati.ventasbasico.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JPAUtil {

    private static final EntityManagerFactory emf =
            Persistence.createEntityManagerFactory("VentasPU");

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

}