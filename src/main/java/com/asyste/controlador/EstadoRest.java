package com.asyste.controlador;

import com.asyste.datos.EstadoDAO;
import com.asyste.entidad.Estado;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.SQLException;
import java.util.List;

@Path("/estados")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EstadoRest {

    private final EstadoDAO estadoDAO = new EstadoDAO();

    @GET
    public Response listarEstados() {
        try {
            List<Estado> estados = estadoDAO.obtenerEstados();
            return Response.ok(estados).build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("Error al obtener estados: " + e.getMessage())
                           .build();
        }
    }
}
