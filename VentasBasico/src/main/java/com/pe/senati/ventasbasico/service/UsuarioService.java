package com.pe.senati.ventasbasico.service;

import com.pe.senati.ventasbasico.dao.UsuarioDAO;
import com.pe.senati.ventasbasico.model.Usuario;
import com.pe.senati.ventasbasico.util.PasswordUtil;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class UsuarioService {

    @Inject
    private UsuarioDAO dao;

    public boolean login(String user, String pass) {

        if (user == null || user.isBlank() || pass == null) {
            return false;
        }

        Usuario u = dao.buscarPorUsername(user.trim());

        if (u == null || Boolean.FALSE.equals(u.getEstado())) {
            return false;
        }

        return PasswordUtil.verify(pass, u.getPassword());

    }
}
