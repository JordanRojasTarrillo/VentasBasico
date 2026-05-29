package com.pe.senati.ventasbasico.controller;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

/**
 * Lecturas de sesión para la capa de vista (EL). Bean pequeño y {@link ApplicationScoped}
 * para que el avatar y similares no dependan de otros controladores que a veces quedan
 * desactualizados en el despliegue de Tomcat.
 */
@Named("sesionVista")
@ApplicationScoped
public class SesionVistaBean {

    /**
     * Primera letra del usuario autenticado (clave de sesión {@code authUsername}).
     * EL: {@code sesionVista.letraUsuario}.
     */
    public String getLetraUsuario() {
        FacesContext fc = FacesContext.getCurrentInstance();
        if (fc == null) {
            return "?";
        }
        Object u = fc.getExternalContext().getSessionMap().get("authUsername");
        if (u == null) {
            return "?";
        }
        String s = String.valueOf(u).trim();
        return s.isEmpty() ? "?" : s.substring(0, 1).toUpperCase();
    }
}
