package com.asyste.servicio;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import com.asyste.entidad.BalanceEconomico;
import org.apache.poi.ss.usermodel.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;


public class ExcelBalanceService {
    
     /**
     * Genera un archivo Excel con la lista de balances
     * @param lista Lista de balances económicos
     * @return Byte array del Excel generado
     * @throws IOException
     */
    public byte[] generarExcelBalances(List<BalanceEconomico> lista) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Balance General");

            //  Estilo para encabezados
            CellStyle headerStyle = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            headerStyle.setFont(font);

            //  Estilo para formato moneda Q
            CellStyle currencyStyle = workbook.createCellStyle();
            DataFormat format = workbook.createDataFormat();
            currencyStyle.setDataFormat(format.getFormat("\"Q\"#,##0.00"));

            //  Crear encabezados
            String[] headers = {"ID Balance", "No. Cotización", "Monto Total", "Fecha Registro"};
            Row headerRow = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            //  Llenar filas con datos
            int rowNum = 1;
            double sumaMontoTotal = 0.0;

            for (BalanceEconomico b : lista) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(b.getBalanceID());
                row.createCell(1).setCellValue(b.getCotizacionNo());

                Cell montoCell = row.createCell(2);
                montoCell.setCellValue(b.getMontoTotal().doubleValue());
                montoCell.setCellStyle(currencyStyle); // 💰 aplica formato Q

                row.createCell(3).setCellValue(b.getFechaRegistro().toString());

                sumaMontoTotal += b.getMontoTotal().doubleValue();
            }

            //  Agregar fila de TOTAL GENERAL
            Row totalRow = sheet.createRow(rowNum);
            Cell totalLabelCell = totalRow.createCell(1);
            totalLabelCell.setCellValue("TOTAL GENERAL");
            totalLabelCell.setCellStyle(headerStyle);

            Cell totalValueCell = totalRow.createCell(2);
            totalValueCell.setCellValue(sumaMontoTotal);
            totalValueCell.setCellStyle(currencyStyle); // 💰 aplica formato Q

            //  Ajustar ancho de columnas automáticamente
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }

            //  Convertir a ByteArray
            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                workbook.write(out);
                return out.toByteArray();
            }
        }
    }
}


