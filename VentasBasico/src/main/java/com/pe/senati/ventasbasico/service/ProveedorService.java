package com.pe.senati.ventasbasico.service;

import com.pe.senati.ventasbasico.dao.ProveedorDAO;
import com.pe.senati.ventasbasico.model.Proveedor;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class ProveedorService {

    @Inject
    private ProveedorDAO dao;

    /**
     * Crea un nuevo proveedor validando unicidad de RUC y razón social obligatoria.
     */
    public Proveedor crear(String ruc, String razonSocial, String telefono, String direccion) {
        validarRazonSocial(razonSocial);
        validarRucUnico(ruc, null);

        Proveedor p = new Proveedor(
                ruc != null ? ruc.trim() : null,
                razonSocial.trim(),
                telefono != null ? telefono.trim() : null,
                direccion != null ? direccion.trim() : null
        );
        dao.guardar(p);
        return p;
    }

    /**
     * Actualiza razón social, teléfono y dirección de un proveedor existente.
     */
    public void actualizar(Proveedor p) {
        validarRazonSocial(p.getRazonSocial());
        dao.actualizar(p);
    }

    /**
     * Baja lógica: no elimina el registro ni sus compras históricas.
     */
    public void desactivar(Integer id) {
        dao.desactivar(id);
    }

    public List<Proveedor> listarActivos() {
        return dao.listarActivos();
    }

    public List<Proveedor> buscarPorFiltro(String filtro) {
        return dao.buscarPorFiltro(filtro);
    }

    public Proveedor buscarPorId(Integer id) {
        return dao.buscarPorId(id);
    }

    // ── Validaciones ──────────────────────────────────────────────────────────

    private void validarRazonSocial(String razonSocial) {
        if (razonSocial == null || razonSocial.isBlank()) {
            throw new IllegalArgumentException("La razón social es obligatoria.");
        }
    }

    private void validarRucUnico(String ruc, Integer idExcluir) {
        if (ruc == null || ruc.isBlank()) return;
        Proveedor existente = dao.buscarPorRuc(ruc.trim());
        if (existente != null && !existente.getId().equals(idExcluir)) {
            throw new IllegalArgumentException("El RUC/DNI ya está registrado.");
        }
    }
}
