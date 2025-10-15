package com.asyste.controlador;

import com.asyste.entidad.CondicionServicio;
import com.asyste.datos.ServicioCondiciones;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/cotizaciones/condiciones")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CondicionServicioResource {

    @Inject
    ServicioCondiciones servicioCondiciones;

    //  Obtener condiciones de una plantilla
    @GET
    @Path("/{plantillaID}")
    public List<CondicionServicio> obtenerCondicionesPorPlantilla(@PathParam("plantillaID") int plantillaID) {
        return servicioCondiciones.obtenerPorPlantilla(plantillaID);
    }

    //  Crear nueva condición
    @POST
    public Response crearCondicion(CondicionServicio condicion) {
        if (condicion.getDescripcion() == null || condicion.getDescripcion().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                        .entity("La descripción no puede estar vacía").build();
        }
        boolean creada = servicioCondiciones.agregar(condicion);
        if (creada) {
            return Response.status(Response.Status.CREATED).entity(condicion).build();
        }
        return Response.status(Response.Status.BAD_REQUEST).build();
    }


    //  Actualizar condición
    @PUT
    @Path("/{id}")
    public Response actualizarCondicion(@PathParam("id") int id, CondicionServicio condicion) {
        condicion.setCondicionID(id);
        boolean actualizada = servicioCondiciones.actualizar(condicion);
        if (actualizada) {
            return Response.ok(condicion).build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    //  Eliminar condición (soft delete)
    @DELETE
    @Path("/{id}")
    public Response eliminarCondicion(@PathParam("id") int id) {
        boolean eliminada = servicioCondiciones.eliminar(id);
        if (eliminada) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }
}
