package com.asyste.controlador;

import com.asyste.entidad.CotizacionDetalleDTO;
import com.asyste.servicio.CotizacionExcelService;
import com.asyste.servicio.CotizacionService;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.*;

@Path("/cotizaciones/excel")
@Produces("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
public class ExcelRest {

    @Inject
    CotizacionService cotizacionService;

    @Inject
    CotizacionExcelService excelService;
    @GET
    @Path("/{cotizacionNo}")
    public Response generarExcel(@PathParam("cotizacionNo") String cotizacionNo) {
        try {
            // 1️⃣ Obtener la cotización
            CotizacionDetalleDTO cotizacion = cotizacionService.obtenerDetalle(cotizacionNo);
            if (cotizacion == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("No se encontró la cotización: " + cotizacionNo)
                        .build();
            }

            // 2️⃣ Generar Excel
            byte[] excelBytes = excelService.generarExcel(cotizacion);

            // 3️⃣ Retornar Excel
            return Response.ok(excelBytes)
                    .header("Content-Disposition", "attachment; filename=\"cotizacion_" + cotizacionNo + ".xlsx\"")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al generar Excel: " + e.getMessage())
                    .build();
        }
    }
}
