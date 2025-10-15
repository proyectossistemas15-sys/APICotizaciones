package com.asyste.controlador;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;

import com.asyste.servicio.CotizacionService;
import com.asyste.servicio.ExcelCotizacionGeneral;
import com.asyste.entidad.CotizacionDetalleDTO;


import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@Path("/cotizaciones/excel")
public class ExcelTodasCotizaciones {

    @Inject
    CotizacionService cotizacionService;

    @Inject
    ExcelCotizacionGeneral excelService; 
@GET
@Produces("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
public Response descargarExcel(
        @QueryParam("fechaInicio") String fechaInicio,
        @QueryParam("fechaFin") String fechaFin) {
    try {
        // Obtener todas las cotizaciones filtradas por rango de fechas
        List<CotizacionDetalleDTO> lista = cotizacionService
                .obtenerCotizacionesPorRango(fechaInicio, fechaFin);

        if (lista.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("No hay cotizaciones para generar Excel")
                    .build();
        }

        // Generar Excel
        byte[] excelBytes = excelService.generarExcelTodas(lista);

        // Retornar Excel
        return Response.ok(excelBytes)
                .header("Content-Disposition", "attachment; filename=\"cotizaciones.xlsx\"")
                .build();

    } catch (IOException e) {
        e.printStackTrace();
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Error al generar Excel: " + e.getMessage())
                .build();
    } catch (SQLException e) {
        e.printStackTrace();
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Error al obtener cotizaciones: " + e.getMessage())
                .build();
    }
}

}
