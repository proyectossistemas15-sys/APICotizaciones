package com.asyste.controlador;

import com.asyste.entidad.Rol;
import com.asyste.servicio.RolService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/roles")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RolRest {

    @Inject
    RolService rolService;

    @GET
    public List<Rol> listar() {
        return rolService.listarRoles();
    }

    @GET
    @Path("/{id}")
    public Rol obtener(@PathParam("id") int id) {
        return rolService.obtenerRol(id);
    }

    @POST
    public Response crear(Rol rol) {
        if (rolService.crearRol(rol)) {
            return Response.status(Response.Status.CREATED).build();
        }
        return Response.status(Response.Status.BAD_REQUEST).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") int id, Rol rol) {
        rol.setRolID(id);
        if (rolService.actualizarRol(rol)) {
            return Response.ok().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") int id) {
        if (rolService.eliminarRol(id)) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }
}
