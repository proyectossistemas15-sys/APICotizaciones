package com.asyste.controlador;

import com.asyste.datos.UsuarioDAO;
import com.asyste.entidad.CredencialDTO;
import com.asyste.entidad.Usuario;
import com.asyste.entidad.Respuesta;   
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LoginRest {

    @Inject
    UsuarioDAO usuarioDAO;

    @POST
    @Path("/login")
public Response login(CredencialDTO credencial) {
    Usuario usuario = usuarioDAO.obtenerUsuarioPorCredenciales(
        credencial.getUsuario(),
        credencial.getPassword()
    );

    if (usuario != null) {
    Respuesta resp = new Respuesta();
    resp.setCodigo("S");
    resp.setDescripcion("Login exitoso");
    resp.setUsuario(usuario);  
    return Response.ok(resp).build();
} else {
    Respuesta resp = new Respuesta();
    resp.setCodigo("N");
    resp.setDescripcion("Credenciales inválidas");
    return Response.status(Response.Status.UNAUTHORIZED).entity(resp).build();
}

}

}
