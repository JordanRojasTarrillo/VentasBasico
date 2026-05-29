package com.pe.senati.ventasbasico.controller;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;

@Named
@RequestScoped
public class LoginGuard implements Serializable {

    @Inject
    private ProductoBean productoBean;

    public void verificarSesion(ComponentSystemEvent event) {

        FacesContext fc = FacesContext.getCurrentInstance();

        Object user = fc.getExternalContext()
                .getSessionMap()
                .get("authUsername");

        if (user == null) {

            fc.getApplication()
                    .getNavigationHandler()
                    .handleNavigation(fc, null, "/login.xhtml?faces-redirect=true");

            fc.responseComplete();

            return;
        }

        /* Refresco de inventario aquí: el listener con ComponentSystemEvent en el bean de sesión
           a veces falla con MethodNotFoundException (proxy CDI). */
        String viewId = fc.getViewRoot() != null ? fc.getViewRoot().getViewId() : "";
        if (viewId.contains("/productos/lista")) {
            productoBean.onVistaListaGet();
        }

    }
}
