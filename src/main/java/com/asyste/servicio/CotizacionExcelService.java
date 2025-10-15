package com.asyste.servicio;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.asyste.entidad.CotizacionDetalleDTO;
import com.asyste.entidad.ItemCotizacionDTO;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.poi.ss.usermodel.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;


@ApplicationScoped
public class CotizacionExcelService {

    public byte[] generarExcel(CotizacionDetalleDTO detalleDTO) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Cotización " + detalleDTO.getCotizacionNo());

            // Encabezado
            String[] columnas = {
                "No. Cotización","Cliente","Empresa","NIT","Dirección","Fecha","Validez (días)",
                "Asesor","Teléfono","Correo","Fecha Inicio","Aspectos a considerar","Estado",
                "Cantidad Cotización","Costo Unitario Cotización","Costo Total Cotización",
                "Item Cantidad","Item Descripción","Item Precio Unitario","Item Total",
                "Nombre Servicio","Descripción Servicio","Incluye","Cláusula"
            };

            int rownum = 0;
            Row header = sheet.createRow(rownum++);
            for (int i = 0; i < columnas.length; i++) {
                header.createCell(i).setCellValue(columnas[i]);
            }

            // Fila de datos
            Row row = sheet.createRow(rownum++);
            int colnum = 0;

            row.createCell(colnum++).setCellValue(detalleDTO.getCotizacionNo());
            row.createCell(colnum++).setCellValue(detalleDTO.getNombreCliente());
            row.createCell(colnum++).setCellValue(detalleDTO.getEmpresa());
            row.createCell(colnum++).setCellValue(detalleDTO.getNit());
            row.createCell(colnum++).setCellValue(detalleDTO.getDireccion());
            row.createCell(colnum++).setCellValue(detalleDTO.getFecha() != null ? detalleDTO.getFecha().toString() : "");
            row.createCell(colnum++).setCellValue(detalleDTO.getValidezDias() != null ? detalleDTO.getValidezDias() : 0);
            row.createCell(colnum++).setCellValue(detalleDTO.getAsesor());
            row.createCell(colnum++).setCellValue(detalleDTO.getTelefono());
            row.createCell(colnum++).setCellValue(detalleDTO.getCorreo());
            row.createCell(colnum++).setCellValue(detalleDTO.getFechaInicio() != null ? detalleDTO.getFechaInicio().toString() : "");
            row.createCell(colnum++).setCellValue(detalleDTO.getAspectosConsiderar());
            row.createCell(colnum++).setCellValue(detalleDTO.getEstado());
            row.createCell(colnum++).setCellValue(detalleDTO.getCantidad());
            row.createCell(colnum++).setCellValue(detalleDTO.getCostoUnitario());
            row.createCell(colnum++).setCellValue(detalleDTO.getCostoTotal());

            
            // Items de la cotización (horizontal)
            if (detalleDTO.getItems() != null && !detalleDTO.getItems().isEmpty()) {
                for (ItemCotizacionDTO item : detalleDTO.getItems()) {
                    row.createCell(colnum++).setCellValue(item.getCantidad());
                    row.createCell(colnum++).setCellValue(item.getDescripcion() != null ? item.getDescripcion() : "");
                    row.createCell(colnum++).setCellValue(item.getPrecioUnitario() != null ? item.getPrecioUnitario().doubleValue() : 0);
                    row.createCell(colnum++).setCellValue(item.getTotalItem() != null ? item.getTotalItem().doubleValue() : 0);
                    row.createCell(colnum++).setCellValue(item.getNombreServicio() != null ? item.getNombreServicio() : "");
                    row.createCell(colnum++).setCellValue(item.getDescripcionServicio() != null ? item.getDescripcionServicio() : "");
                    row.createCell(colnum++).setCellValue(item.getIncluye() != null ? item.getIncluye() : "");
                    row.createCell(colnum++).setCellValue(item.getClausula() != null ? item.getClausula() : "");
                }
            }

            // Ajustar ancho de columnas
            for (int i = 0; i < columnas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Escribir Excel en memoria
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            workbook.write(baos);

            return baos.toByteArray();
        }
    }
}

