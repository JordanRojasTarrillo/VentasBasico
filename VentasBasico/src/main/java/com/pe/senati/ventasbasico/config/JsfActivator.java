package com.pe.senati.ventasbasico.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.faces.annotation.FacesConfig;

/**
 * Activa la integración CDI/JSF (features 2.3+) en contenedores servlet (Tomcat).
 *
 * Sin este "activator", algunos scopes/anotaciones de JSF (por ejemplo, @ViewScoped CDI)
 * pueden comportarse de forma errática (beans que se recrean en postback, flags que se pierden,
 * duplicados al actualizar, etc.).
 */
@FacesConfig(version = FacesConfig.Version.JSF_2_3)
@ApplicationScoped
public class JsfActivator {
    // Intencionalmente vacío.
}

