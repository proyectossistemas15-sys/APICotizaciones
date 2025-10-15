package com.asyste.servicio;

import com.asyste.datos.Roles;
import com.asyste.entidad.Rol;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;

@ApplicationScoped
public class RolService {

    @Inject
    Roles rolesDAO;

    public List<Rol> listarRoles() {
        return rolesDAO.listar();
    }

    public Rol obtenerRol(int id) {
        return rolesDAO.obtener(id);
    }

    public boolean crearRol(Rol rol) {
        return rolesDAO.crear(rol);
    }

    public boolean actualizarRol(Rol rol) {
        return rolesDAO.actualizar(rol);
    }

    public boolean eliminarRol(int id) {
        return rolesDAO.eliminar(id);
    }
}
