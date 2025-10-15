package com.asyste.controlador;

import java.time.LocalDate;
import java.util.List;

import com.asyste.datos.CotizacionConsultaDAO;
import com.asyste.datos.CotizacionDAO;
import com.asyste.entidad.Alerta;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Response;

@Path("/alertas")
public class AlertasResource {

    @Inject
    CotizacionConsultaDAO consultaDAO;  // Para SELECT
    @Inject
    CotizacionDAO cotizacionDAO;        // Para INSERT/DELETE

    // 1. Obtener alertas próximas a vencer
    @GET
    @Path("/proximas")
    public Response alertasProximasAVencer() {
        try {
            List<Alerta> alertas = consultaDAO.obtenerAlertasProximasAVencer();
            if (alertas.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("No hay alertas próximas a vencer")
                        .build();
            }
            return Response.ok(alertas).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener alertas próximas a vencer: " + e.getMessage())
                    .build();
        }
    }

    // 2. Obtener alertas vencidas
    @GET
    @Path("/vencidas")
    public Response alertasVencidas() {
        try {
            List<Alerta> alertas = consultaDAO.obtenerAlertasVencidas();
            if (alertas.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("No hay alertas vencidas")
                        .build();
            }
            return Response.ok(alertas).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener alertas vencidas: " + e.getMessage())
                    .build();
        }
    }

    // 3. Mover alerta a CotizacionesVencidas y eliminarla de Alertas
    @POST
    @Path("/mover/{alertaId}")
    public Response moverAlertaAVencidas(@PathParam("alertaId") int alertaId) {
        try {
            boolean exito = cotizacionDAO.moverAlertaAVencidas(alertaId); // Método que hace INSERT en CotizacionesVencidas + DELETE
            if (exito) {
                return Response.ok("Alerta movida a CotizacionesVencidas correctamente").build();
            } else {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("No se encontró la alerta con ID: " + alertaId)
                        .build();
            }
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al mover alerta a vencidas: " + e.getMessage())
                    .build();
        }
    }

    // Mantener tus endpoints originales
    @GET
    @Path("/alerta/{cotizacionNo}")
    public Response alertasPorCotizacion(@PathParam("cotizacionNo") String cotizacionNo) {
        try {
            List<Alerta> alertas = consultaDAO.obtenerAlertasPorCotizacion(cotizacionNo);
            if (alertas.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("No hay alertas para la cotización " + cotizacionNo)
                        .build();
            }
            return Response.ok(alertas).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener alertas: " + e.getMessage())
                    .build();
        }
    }

    @GET
    @Path("alerta/rango")
    public Response alertasPorRango(@QueryParam("inicio") String inicioStr,
                                     @QueryParam("fin") String finStr) {
        try {
            LocalDate inicio = LocalDate.parse(inicioStr);
            LocalDate fin = LocalDate.parse(finStr);

            List<Alerta> alertas = consultaDAO.obtenerAlertasPorRango(inicio, fin);

            if (alertas.isEmpty()) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("No hay alertas en el rango de fechas indicado")
                        .build();
            }
            return Response.ok(alertas).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al obtener alertas: " + e.getMessage())
                    .build();
        }
    }
}
