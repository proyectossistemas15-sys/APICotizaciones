package com.asyste.controlador;

import com.asyste.entidad.BalanceEconomico;
import com.asyste.servicio.ExcelBalanceService;
import com.asyste.datos.CotizacionConsultaDAO;  // Asegúrate de que esta es tu clase DAO

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Path("/balances")
public class BalanceExcelRest {

    private final CotizacionConsultaDAO consultaDAO = new CotizacionConsultaDAO();

    @GET
    @Path("/rango/excel")
    @Produces("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    public Response BalanceExcel(@QueryParam("inicio") String inicio,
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

            //  Usamos la clase aparte ExcelService
            ExcelBalanceService  excelService = new ExcelBalanceService ();
            byte[] excelBytes = excelService.generarExcelBalances(lista);

            return Response.ok(excelBytes)
                    .header("Content-Disposition", "attachment; filename=\"balances.xlsx\"")
                    .build();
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
}
