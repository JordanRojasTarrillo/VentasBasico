package com.pe.senati.ventasbasico.config;

import com.pe.senati.ventasbasico.dao.UsuarioDAO;
import com.pe.senati.ventasbasico.model.Usuario;
import com.pe.senati.ventasbasico.util.PasswordUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Crea el usuario admin (contraseña 123456, hasheada) si la tabla está vacía.
 * Adecuado para desarrollo; en producción cree usuarios por proceso controlado.
 */
@WebListener
public class BootstrapUsuarioListener implements ServletContextListener {

    private static final String DEFAULT_USER = "admin";
    private static final String DEFAULT_PASS = "123456";

    @Override
    public void contextInitialized(ServletContextEvent sce) {

        UsuarioDAO dao = new UsuarioDAO();

        if (dao.contar() > 0) {
            return;
        }

        Usuario admin = new Usuario();
        admin.setUsername(DEFAULT_USER);
        admin.setPassword(PasswordUtil.hash(DEFAULT_PASS));
        admin.setEstado(true);

        dao.guardar(admin);
    }
}
