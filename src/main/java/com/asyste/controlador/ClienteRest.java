package com.asyste.controlador;

import com.asyste.entidad.Cliente;
import com.asyste.servicio.ClienteService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClienteRest {

    @Inject
    ClienteService clienteService;

    @GET
    public List<Cliente> listar() {
        return clienteService.listarClientes();
    }

    @GET
    @Path("/{nit}")
    public Response obtener(@PathParam("nit") String nit) {
        Cliente cliente = clienteService.obtenerCliente(nit);
        if (cliente == null) {
            return Response.status(Response.Status.NOT_FOUND)
                           .entity("{\"mensaje\":\"Cliente no encontrado\"}")
                           .type(MediaType.APPLICATION_JSON)
                           .build();
        }
        return Response.ok(cliente).build();
    }

    @POST
    public Response crear(Cliente cliente) {
        if (clienteService.crearCliente(cliente)) {
            return Response.status(Response.Status.CREATED)
                           .entity(cliente)
                           .build();
        }
        return Response.status(Response.Status.BAD_REQUEST)
                       .entity("{\"mensaje\":\"Error al crear cliente\"}")
                       .build();
    }

    @PUT
    @Path("/{nit}")
    public Response actualizar(@PathParam("nit") String nit, Cliente cliente) {
        cliente.setNit(nit);
        if (clienteService.actualizarCliente(cliente)) {
            return Response.ok(cliente).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"mensaje\":\"Cliente no encontrado\"}")
                       .build();
    }

    @DELETE
    @Path("/{nit}")
    public Response eliminar(@PathParam("nit") String nit) {
        if (clienteService.eliminarCliente(nit)) {
            return Response.noContent().build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                       .entity("{\"mensaje\":\"Cliente no encontrado\"}")
                       .build();
    }
}
