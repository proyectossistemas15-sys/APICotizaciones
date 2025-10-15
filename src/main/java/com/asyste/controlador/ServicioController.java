package com.asyste.controlador;

import com.asyste.datos.ServicioDAO;
import com.asyste.entidad.Servicio;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.util.List;


@Path("/servicios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ServicioController {
    private final ServicioDAO dao = new ServicioDAO();

    @GET
    public List<Servicio> listar() throws SQLException {
        return dao.listar();
    }

    @GET
    @Path("/{id}")
    public Servicio obtener(@PathParam("id") int id) throws SQLException {
        return dao.obtener(id);
    }

    @POST
    public Response crear(Servicio servicio) throws SQLException {
        dao.crear(servicio);
        return Response.status(Response.Status.CREATED).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") int id, Servicio servicio) throws SQLException {
        servicio.setServicioID(id);
        dao.actualizar(servicio);
        return Response.ok().build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") int id) throws SQLException {
        dao.eliminar(id);
        return Response.noContent().build();
    }
}
