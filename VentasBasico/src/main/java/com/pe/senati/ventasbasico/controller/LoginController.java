package com.pe.senati.ventasbasico.controller;

import com.pe.senati.ventasbasico.service.UsuarioService;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ComponentSystemEvent;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpSession;

import java.io.Serializable;

@Named("loginController")
@SessionScoped
public class LoginController implements Serializable {

    private String username;
    private String password;

    @Inject
    private UsuarioService usuarioService;

    /**
     * Desde index.xhtml: si hay sesión válida → lista de productos; si no → login.
     * Debe aceptar {@link ComponentSystemEvent} porque JSF lo pasa en {@code preRenderView}.
     */
    public void enrutarDesdeInicio(ComponentSystemEvent event) {

        FacesContext fc = FacesContext.getCurrentInstance();

        Object user = fc.getExternalContext()
                .getSessionMap()
                .get("authUsername");

        String destino = user != null
                ? "/views/productos/lista.xhtml?faces-redirect=true"
                : "/login.xhtml?faces-redirect=true";

        fc.getApplication()
                .getNavigationHandler()
                .handleNavigation(fc, null, destino);

        fc.responseComplete();

    }

    public String login() {

        boolean valido = usuarioService.login(username, password);

        if (valido) {

            FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getSessionMap()
                    .put("authUsername", username.trim());

            password = null;

            return "/index.xhtml?faces-redirect=true";

        }

        password = null;

        return "/login.xhtml?faces-redirect=true&error=1";

    }

    public String logout() {

        FacesContext fc = FacesContext.getCurrentInstance();

        HttpSession session = (HttpSession) fc.getExternalContext().getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return "/login.xhtml?faces-redirect=true";

    }

    /**
     * Primera letra del usuario en sesión (opcional; en vistas se prefiere {@code sesionVista.letraUsuario}).
     */
    public String getAvatarLetra() {
        Object u = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getSessionMap()
                .get("authUsername");
        if (u == null) {
            return "?";
        }
        String s = String.valueOf(u).trim();
        return s.isEmpty() ? "?" : s.substring(0, 1).toUpperCase();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
