package com.asyste.servicio;

import com.asyste.datos.UsuarioDAO;
import com.asyste.entidad.Usuario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class UsuarioService {

    @Inject
    UsuarioDAO usuarioDAO;

    // Listar todos los usuarios
    public List<Usuario> listarUsuarios() {
        List<Usuario> usuarios = usuarioDAO.listarUsuarios();
        usuarios.forEach(this::asignarPermisos);
        return usuarios;
    }

    // Obtener usuario por ID
    public Usuario obtenerUsuario(int id) {
        Usuario usuario = usuarioDAO.obtenerUsuario(id);
        if (usuario != null) {
            asignarPermisos(usuario);
        }
        return usuario;
    }

    // Crear usuario
    public boolean crearUsuario(Usuario usuario, String password) {
        boolean creado = usuarioDAO.crearUsuario(usuario, password);
        if (creado) {
            asignarPermisos(usuario);
        }
        return creado;
    }

    // Actualizar usuario
    public boolean actualizarUsuario(Usuario usuario) {
        boolean actualizado = usuarioDAO.actualizarUsuario(usuario);
        if (actualizado) {
            asignarPermisos(usuario);
        }
        return actualizado;
    }

    // Eliminar usuario
    public boolean eliminarUsuario(int id) {
        return usuarioDAO.eliminarUsuario(id);
    }

    // Obtener usuario por credenciales (login)
    public Usuario obtenerUsuarioPorCredenciales(String username, String password) {
        Usuario usuario = usuarioDAO.obtenerUsuarioPorCredenciales(username, password);
        if (usuario != null) {
            asignarPermisos(usuario);
        }
        return usuario;
    }

    // Asignar permisos según rol
    private void asignarPermisos(Usuario usuario) {
        List<String> permisos = new ArrayList<>();
        switch (usuario.getRolID()) {
            case 1: // Administrador
                permisos.add("ControlTotal");
                permisos.add("CrearUsuarios");
                permisos.add("EditarUsuarios");
                permisos.add("EliminarUsuarios");
                permisos.add("VerReportes");
                permisos.add("GestionClientes");
                permisos.add("GenerarCotizaciones");
                permisos.add("SeguimientoCotizaciones");
                break;
            case 2: // Supervisor
                permisos.add("ControlTotal");
                permisos.add("GestionClientes");
                permisos.add("GenerarCotizaciones");
                permisos.add("SeguimientoCotizaciones");
                permisos.add("VerReportes");
                break;
            case 3: // Técnico
                permisos.add("CrearClientes");
                permisos.add("GenerarCotizaciones");
                permisos.add("SeguimientoCotizaciones");
                break;
            default:
                permisos.add("SinPermisos");
        }
        usuario.setPermisos(permisos);
    }
}
