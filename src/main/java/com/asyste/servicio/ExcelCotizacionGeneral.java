package com.asyste.servicio;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.asyste.entidad.CotizacionDetalleDTO;
import com.asyste.entidad.ItemCotizacionDTO;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ExcelCotizacionGeneral {
    
    public byte[] generarExcelTodas(List<CotizacionDetalleDTO> lista) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Cotizaciones");

            // Encabezado
            Row header = sheet.createRow(0);
            String[] columnas = {
                "No. Cotización","Cliente","Empresa","NIT","Dirección","Fecha",
                "Validez (días)","Asesor","Teléfono","Correo","Fecha Inicio",
                "Aspectos a considerar","Estado","Cantidad Cotización",
                "Costo Unitario Cotización","Costo Total Cotización",
                "Item Cantidad","Item Descripción","Item Precio Unitario","Item Total",
                "Nombre Servicio","Descripción Servicio","Incluye","Cláusula"
            };

            for (int i = 0; i < columnas.length; i++) {
                header.createCell(i).setCellValue(columnas[i]);
            }

            int rownum = 1;

            for (CotizacionDetalleDTO detalle : lista) {
                Row row = sheet.createRow(rownum++);
                int colnum = 0;

                row.createCell(colnum++).setCellValue(detalle.getCotizacionNo());
                row.createCell(colnum++).setCellValue(detalle.getNombreCliente());
                row.createCell(colnum++).setCellValue(detalle.getEmpresa());
                row.createCell(colnum++).setCellValue(detalle.getNit());
                row.createCell(colnum++).setCellValue(detalle.getDireccion());
                row.createCell(colnum++).setCellValue(detalle.getFecha() != null ? detalle.getFecha().toString() : "");
                row.createCell(colnum++).setCellValue(detalle.getValidezDias() != null ? detalle.getValidezDias() : 0);
                row.createCell(colnum++).setCellValue(detalle.getAsesor());
                row.createCell(colnum++).setCellValue(detalle.getTelefono());
                row.createCell(colnum++).setCellValue(detalle.getCorreo());
                row.createCell(colnum++).setCellValue(detalle.getFechaInicio() != null ? detalle.getFechaInicio().toString() : "");
                row.createCell(colnum++).setCellValue(detalle.getAspectosConsiderar());
                row.createCell(colnum++).setCellValue(detalle.getEstado());
                row.createCell(colnum++).setCellValue(detalle.getCantidad() );
                row.createCell(colnum++).setCellValue(detalle.getCostoUnitario());
                row.createCell(colnum++).setCellValue(detalle.getCostoTotal());

                // Items
                if (detalle.getItems() != null && !detalle.getItems().isEmpty()) {
                    for (ItemCotizacionDTO item : detalle.getItems()) {
                        row.createCell(colnum++).setCellValue(item.getCantidad());
                        row.createCell(colnum++).setCellValue(item.getDescripcion());
                        row.createCell(colnum++).setCellValue(item.getPrecioUnitario() != null ? item.getPrecioUnitario().doubleValue() : 0);
                        row.createCell(colnum++).setCellValue(item.getTotalItem() != null ? item.getTotalItem().doubleValue() : 0);
                        row.createCell(colnum++).setCellValue(item.getNombreServicio());
                        row.createCell(colnum++).setCellValue(item.getDescripcionServicio());
                        row.createCell(colnum++).setCellValue(item.getIncluye());
                        row.createCell(colnum++).setCellValue(item.getClausula());
                    }
                }
            }

            // Ajustar ancho columnas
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
