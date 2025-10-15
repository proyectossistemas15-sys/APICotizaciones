package com.asyste.controlador;

import com.asyste.entidad.Usuario;
import com.asyste.servicio.UsuarioService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioRest {

    @Inject
    UsuarioService usuarioService;

    // Listar todos los usuarios
    @GET
    public List<Usuario> listar() {
        return usuarioService.listarUsuarios();
    }

    // Obtener usuario por ID
    @GET
    @Path("/{id}")
    public Usuario obtener(@PathParam("id") int id) {
        return usuarioService.obtenerUsuario(id);
    }

    // Crear un nuevo usuario
    @POST
    public Response crear(Usuario usuario) {
        // Aquí se puede obtener el password de usuario.getPassword()
        if (usuarioService.crearUsuario(usuario, usuario.getPassword())) {
            return Response.status(Response.Status.CREATED).build();
        }
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    // Actualizar un usuario existente
    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") int id, Usuario usuario) {
        usuario.setUsuarioID(id);
        if (usuarioService.actualizarUsuario(usuario)) {
            return Response.ok().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    // Eliminar usuario
    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") int id) {
        if (usuarioService.eliminarUsuario(id)) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    // Opcional: Login
    @POST
    @Path("/login")
    public Response login(Usuario usuario) {
        Usuario u = usuarioService.obtenerUsuarioPorCredenciales(usuario.getUsuario(), usuario.getPassword());
        if (u != null) {
            return Response.ok(u).build();
        } else {
            return Response.status(Response.Status.UNAUTHORIZED).entity("Usuario o contraseña incorrectos").build();
        }
    }
}
