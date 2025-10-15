package com.asyste.controlador;

import com.asyste.datos.CotizacionConsultaDAO;
import com.asyste.datos.CotizacionDAO;
import com.asyste.entidad.BalanceEconomico;
import com.asyste.entidad.Cotizacion;
import com.asyste.entidad.CotizacionDetalleDTO;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;




@Path("/cotizaciones")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CotizacionConsultaRest {

    private final CotizacionConsultaDAO consultaDAO = new CotizacionConsultaDAO();
    private final CotizacionDAO cotizacionDAO = new CotizacionDAO();

    public static class EstadoUpdateDTO {
        public int estadoId;
        public String comentarios;
    }
    
   
    // CREAR NUEVA COTIZACIÓN
  
   @POST
public Response crearCotizacion(Cotizacion dto) {
    try {
        String cotizacionNo = cotizacionDAO.crearCotizacion(dto);

        Map<String, String> response = new HashMap<>();
        response.put("cotizacionNo", cotizacionNo);
        response.put("mensaje", "Cotización creada correctamente");
        return Response.status(Response.Status.CREATED).entity(response).build();

    } catch (SQLException e) {
        e.printStackTrace();
        Map<String, Object> error = new HashMap<>();
        error.put("mensaje", "Error al crear cotización: " + e.getMessage());

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(error).build();
    }
}



  
    // LISTAR TODAS LAS COTIZACIONES (BÁSICO)
  
    @GET
    public Response getCotizaciones() {
        try {
            List<CotizacionDetalleDTO> lista = consultaDAO.obtenerCotizacionesBasico();
            return lista.isEmpty()
                    ? Response.status(Response.Status.NOT_FOUND).entity("No hay cotizaciones").build()
                    : Response.ok(lista).build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("Error al obtener cotizaciones: " + e.getMessage())
                           .build();
        }
    }

  
    // COTIZACIONES CON SEGUIMIENTO
  
    @GET
    @Path("/seguimiento")
    public Response getCotizacionesConSeguimiento() {
        try {
            List<CotizacionDetalleDTO> lista = consultaDAO.obtenerCotizacionesConSeguimiento();
            return lista.isEmpty()
                    ? Response.status(Response.Status.NOT_FOUND).entity("No hay cotizaciones con seguimiento").build()
                    : Response.ok(lista).build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("Error al obtener cotizaciones con seguimiento: " + e.getMessage())
                           .build();
        }
    }

  
    // COTIZACIONES POR CLIENTE
  
    @GET
@Path("/cliente/nit/{nit}")
public Response getCotizacionesPorNit(@PathParam("nit") String nit) {
    try {
        List<CotizacionDetalleDTO> lista = consultaDAO.obtenerCotizacionesPorNit(nit);
        return lista.isEmpty()
                ? Response.status(Response.Status.NOT_FOUND)
                          .entity("No se encontraron cotizaciones para el NIT " + nit)
                          .build()
                : Response.ok(lista).build();
    } catch (SQLException e) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                       .entity("Error al obtener cotizaciones por NIT: " + e.getMessage())
                       .build();
    }
}


  
    // COTIZACIONES POR RANGO DE FECHAS
  
    @GET
    @Path("/rango")
    public Response getCotizacionesPorRango(@QueryParam("inicio") String inicio,
                                            @QueryParam("fin") String fin) {
        try {
            List<CotizacionDetalleDTO> lista = consultaDAO.obtenerCotizacionesPorRango(inicio, fin);
            return lista.isEmpty()
                    ? Response.status(Response.Status.NOT_FOUND).entity("No se encontraron cotizaciones en el rango").build()
                    : Response.ok(lista).build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("Error al obtener cotizaciones por rango: " + e.getMessage())
                           .build();
        }
    }

  
    // COTIZACIONES POR ESTADO
  
    @GET
    @Path("/estado/{estado}")
    public Response getCotizacionesPorEstado(@PathParam("estado") String estado) {
        try {
            List<CotizacionDetalleDTO> lista = consultaDAO.obtenerCotizacionesPorEstado(estado);
            return lista.isEmpty()
                    ? Response.status(Response.Status.NOT_FOUND).entity("No se encontraron cotizaciones con estado " + estado).build()
                    : Response.ok(lista).build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("Error al obtener cotizaciones por estado: " + e.getMessage())
                           .build();
        }
    }

  
    // DETALLE DE UNA COTIZACIÓN
  
    @GET
    @Path("/{cotizacionNo}")
    public Response getDetalle(@PathParam("cotizacionNo") String cotizacionNo) {
        try {
            CotizacionDetalleDTO dto = consultaDAO.obtenerDetalleCotizacion(cotizacionNo);
            return (dto != null)
                    ? Response.ok(dto).build()
                    : Response.status(Response.Status.NOT_FOUND).entity("No se encontró la cotización " + cotizacionNo).build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("Error al obtener detalle de la cotización: " + e.getMessage())
                           .build();
        }
    }

   

  
    // ELIMINAR COTIZACIÓN
  
    @DELETE
    @Path("/{cotizacionNo}")
    public Response eliminarCotizacion(@PathParam("cotizacionNo") String cotizacionNo) {
        try {
            boolean eliminado = cotizacionDAO.eliminarCotizacion(cotizacionNo);
            return eliminado
                    ? Response.ok("Cotización eliminada exitosamente").build()
                    : Response.status(Response.Status.NOT_FOUND).entity("No se encontró la cotización para eliminar").build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                           .entity("Error al eliminar cotización: " + e.getMessage())
                           .build();
        }
    }
   
    // Consultar balance por cotizaciónNo se encontró la cotización
  
    @GET
    @Path("/balance/{cotizacionNo}")
    public Response getBalancePorCotizacion(@PathParam("cotizacionNo") String cotizacionNo) {
        try {
            List<BalanceEconomico> lista = consultaDAO.obtenerBalancesPorCotizacion(cotizacionNo);
            if (lista.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("No se encontraron balances para la cotización " + cotizacionNo)
                        .build();
            }
            return Response.ok(lista).build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener balances: " + e.getMessage())
                    .build();
        }
    }
 // ======================
    // Consultar balances por rango de fechas
    @GET
    @Path("/rango/balance")
    public Response getBalancesPorRango(@QueryParam("inicio") String inicio,
                                        @QueryParam("fin") String fin) {
        try {
            LocalDate fechaInicio = LocalDate.parse(inicio); // yyyy-MM-dd
            LocalDate fechaFin = LocalDate.parse(fin);

            List<BalanceEconomico> lista = consultaDAO.obtenerBalancesPorRango(fechaInicio, fechaFin);
            if (lista.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("No se encontraron balances en el rango especificado")
                        .build();
            }
            return Response.ok(lista).build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener balances: " + e.getMessage())
                    .build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Error en los parámetros de fecha: " + ex.getMessage())
                    .build();
        }
    }
    @GET
@Path("/rango/balance/diario")
public Response getBalanceDiario(@QueryParam("inicio") String inicio,
                                 @QueryParam("fin") String fin) {
    try {
        LocalDate fechaInicio = LocalDate.parse(inicio);
        LocalDate fechaFin = LocalDate.parse(fin);

        List<BalanceEconomico> lista = consultaDAO.obtenerBalanceDiario(fechaInicio, fechaFin);
        if (lista.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("No se encontraron balances diarios en el rango especificado")
                    .build();
        }
        return Response.ok(lista).build();
    } catch (SQLException e) {
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Error al obtener balance diario: " + e.getMessage())
                .build();
    } catch (Exception ex) {
        return Response.status(Response.Status.BAD_REQUEST)
                .entity("Error en los parámetros de fecha: " + ex.getMessage())
                .build();
    }
}

  
    // ACTUALIZAR ESTADO DE UNA COTIZACIÓN
  
    @PUT
    @Path("/{cotizacionNo}/estado")
    public Response actualizarEstado(@PathParam("cotizacionNo") String cotizacionNo,
                                     EstadoUpdateDTO dto) {
        if (dto == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Datos de actualización inválidos")
                    .build();
        }

        try {
            boolean actualizado = consultaDAO.actualizarEstadoSeguro(
                    cotizacionNo,
                    dto.estadoId,
                    dto.comentarios
            );

            if (actualizado) {
                return Response.ok("Estado actualizado correctamente").build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("La cotización ya fue pagada. No se permite actualizar el estado. " + cotizacionNo)
                        .build();
            }

        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al actualizar estado: " + e.getMessage())
                    .build();
        }
    }


   @GET
    @Path("/existentes")
    @Produces(MediaType.APPLICATION_JSON)
    public List<String> obtenerExistentes(@QueryParam("prefijo") String prefijo) throws SQLException {
        // Llamamos a tu método obtenerUltimoCodigo o uno modificado para devolver todos
        return cotizacionDAO.obtenerCodigosExistentes(prefijo);
    }

}
