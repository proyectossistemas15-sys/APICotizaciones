package com.asyste.controlador;

import com.asyste.entidad.CondicionServicio;
import com.asyste.entidad.CotizacionDetalleDTO;
import com.asyste.entidad.ItemCotizacionDTO;
import com.asyste.servicio.CotizacionService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.math.RoundingMode;

@Path("/cotizaciones/pdf")
@Produces("application/pdf")
@Consumes(MediaType.APPLICATION_JSON)
public class CotizacionPDFResource {

    @Inject
    CotizacionService cotizacionService;

    @GET
    @Path("/{cotizacionNo}")
    public Response generarPDF(@PathParam("cotizacionNo") String cotizacionNo) {
        try {
            // 1️⃣ Obtener la cotización
            CotizacionDetalleDTO cotizacion = cotizacionService.obtenerDetalle(cotizacionNo);
            if (cotizacion == null) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity("No se encontró la cotización: " + cotizacionNo)
                        .build();
            }

           // 2️⃣ Obtener las condiciones desde el servicio
        List<CondicionServicio> condiciones = cotizacionService.obtenerCondiciones(
        cotizacionNo,
        cotizacion.getPlantillaID() // usa el id de plantilla del DTO
        );
        if (condiciones == null) {
            condiciones = new ArrayList<>();
        }
        System.out.println("Condiciones cargadas: " + condiciones);

//  Calcular anticipo (70% del total)
BigDecimal total = BigDecimal.valueOf(cotizacion.getCostoTotal()); // convertir double a BigDecimal
BigDecimal anticipo = total.multiply(new BigDecimal("0.70"))
                           .setScale(2, RoundingMode.HALF_UP);

//  Reemplazar "xxxxx" en las condiciones
List<CondicionServicio> condicionesFinales = new ArrayList<>();
for (CondicionServicio condicion : condiciones) {
    String descripcion = condicion.getDescripcion();
    if (descripcion != null && descripcion.contains("xxxxx")) {
        // Reemplaza "xxxxx" con el valor real del anticipo
        descripcion = descripcion.replace("xxxxx", anticipo.toString());
        condicion.setDescripcion(descripcion); // actualizar en el objeto
    }
    condicionesFinales.add(condicion); // agregamos la condición procesada
}


            // 3️⃣ Mapear DTO para PDF
            CotizacionDetalleDTO detalleDTO = new CotizacionDetalleDTO();
            detalleDTO.setCotizacionNo(cotizacion.getCotizacionNo());
            detalleDTO.setNombreCliente(cotizacion.getNombreCliente());
            detalleDTO.setEmpresa(cotizacion.getEmpresa());
            detalleDTO.setNit(cotizacion.getNit());
            detalleDTO.setDireccion(cotizacion.getDireccion());
            detalleDTO.setAsesor(cotizacion.getAsesor());
            detalleDTO.setTelefono(cotizacion.getTelefono());
            detalleDTO.setCorreo(cotizacion.getCorreo());
            detalleDTO.setFechaInicio(cotizacion.getFechaInicio());
            detalleDTO.setAspectosConsiderar(cotizacion.getAspectosConsiderar());
            detalleDTO.setCondiciones(condiciones); 
            detalleDTO.setCantidad(cotizacion.getCantidad());
            detalleDTO.setCostoUnitario(cotizacion.getCostoUnitario());
            detalleDTO.setCostoTotal(cotizacion.getCostoTotal());
            detalleDTO.setDescripcion(cotizacion.getDescripcion());
            detalleDTO.setEstado(cotizacion.getEstado());

            // 4️⃣ Mapear items
            if (cotizacion.getItems() != null && !cotizacion.getItems().isEmpty()) {
                List<ItemCotizacionDTO> items = cotizacion.getItems().stream().map(i -> {
                    ItemCotizacionDTO item = new ItemCotizacionDTO();
                    item.setCantidad(i.getCantidad());
                    item.setDescripcion(i.getDescripcion());
                    item.setPrecioUnitario(i.getPrecioUnitario());
                    item.setTotalItem(i.getPrecioUnitario().multiply(BigDecimal.valueOf(i.getCantidad())));
                    return item;
                }).collect(Collectors.toList());
                detalleDTO.setItems(items);
            } else {
                detalleDTO.setItems(new ArrayList<>());
            }

            // 5️⃣ Generar PDF
            byte[] pdfBytes = PDFGenerator.generarCotizacionPDF(
                    detalleDTO,
                    detalleDTO.getCondiciones()
                    
            );

            // 6️⃣ Retornar PDF
            return Response.ok(pdfBytes)
                    .header("Content-Disposition", "attachment; filename=\"cotizacion_" + cotizacionNo + ".pdf\"")
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error al generar PDF: " + e.getMessage())
                    .build();
        }
    }
}
