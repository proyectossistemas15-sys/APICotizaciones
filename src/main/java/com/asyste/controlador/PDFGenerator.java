package com.asyste.controlador;

import com.asyste.entidad.CotizacionDetalleDTO;
import com.asyste.entidad.CondicionServicio;
import com.asyste.entidad.ItemCotizacionDTO;
import com.util.FooterEventHandler;

import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.property.UnitValue;
import com.itextpdf.layout.property.TextAlignment;
import com.itextpdf.layout.property.VerticalAlignment;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
/*import java.util.Base64;*/
import java.util.List;

public class PDFGenerator {

   public static byte[] generarCotizacionPDF(
        CotizacionDetalleDTO cotizacion,
        List<CondicionServicio> condiciones
) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdfDoc = new PdfDocument(writer);
        pdfDoc.addEventHandler(PdfDocumentEvent.END_PAGE, new FooterEventHandler());
        Document document = new Document(pdfDoc);

        
        // ENCABEZADO CON LOGO
        
        Table header = new Table(UnitValue.createPercentArray(new float[]{1, 1, 1})).useAllAvailableWidth();
        try {
            java.net.URL logoUrl = PDFGenerator.class.getClassLoader().getResource("img/LogoH.png");
            if (logoUrl != null) {
                ImageData imageData = ImageDataFactory.create(logoUrl);
                Image logo = new Image(imageData).scaleToFit(100, 50);
                Cell logoCell = new Cell().add(logo).setBorder(Border.NO_BORDER)
                        .setTextAlignment(TextAlignment.LEFT)
                        .setVerticalAlignment(VerticalAlignment.MIDDLE);
                header.addCell(logoCell);
            } else header.addCell(new Cell().add(new Paragraph("")).setBorder(Border.NO_BORDER));
        } catch (Exception e) {
            header.addCell(new Cell().add(new Paragraph("")).setBorder(Border.NO_BORDER));
        }
        header.addCell(celdaConBorde(cotizacion.getCotizacionNo(), TextAlignment.CENTER, true));
        header.addCell(celdaConBorde(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yy")),
                TextAlignment.RIGHT, false));
        document.add(header);

        
        // DATOS DEL CLIENTE
        
        document.add(new Paragraph("DATOS DEL CLIENTE").setBold().setFontSize(12));
        Table clienteTable = new Table(UnitValue.createPercentArray(new float[]{1, 3})).useAllAvailableWidth();
        clienteTable.addCell(celdaConBorde("NOMBRE:", TextAlignment.LEFT, true));
        clienteTable.addCell(celdaConBorde(cotizacion.getNombreCliente(), TextAlignment.LEFT, false));
        clienteTable.addCell(celdaConBorde("EMPRESA:", TextAlignment.LEFT, true));
        clienteTable.addCell(celdaConBorde(cotizacion.getEmpresa(), TextAlignment.LEFT, false));
        clienteTable.addCell(celdaConBorde("NIT:", TextAlignment.LEFT, true));
        clienteTable.addCell(celdaConBorde(cotizacion.getNit(), TextAlignment.LEFT, false));
        clienteTable.addCell(celdaConBorde("DIRECCIÓN:", TextAlignment.LEFT, true));
        clienteTable.addCell(celdaConBorde(cotizacion.getDireccion(), TextAlignment.LEFT, false));
        document.add(clienteTable);

        
        // ESTADO DE LA COTIZACIÓN
        
        if (cotizacion.getEstado() != null) {
            String estado = cotizacion.getEstado().trim();
            if ("Rechazada".equalsIgnoreCase(estado)) {
                document.add(new Paragraph("ESTADO: " + estado)
                        .setBold().setFontSize(12).setFontColor(ColorConstants.RED).setMarginTop(10));
            } else {
                document.add(new Paragraph("ESTADO: " + estado)
                        .setBold().setFontSize(12).setFontColor(ColorConstants.BLACK).setMarginTop(10));
            }
        } else {
            document.add(new Paragraph("ESTADO: SIN DEFINIR")
                    .setBold().setFontSize(12).setFontColor(ColorConstants.GRAY).setMarginTop(10));
        }

        
        // IMÁGENES GENERALES DEL PROYECTO
        
        /*if ((cotizacion.getImagenAntes() != null && !cotizacion.getImagenAntes().isEmpty()) ||
            (cotizacion.getImagenDespues() != null && !cotizacion.getImagenDespues().isEmpty())) {

            document.add(new Paragraph("IMÁGENES DEL PROYECTO").setBold().setFontSize(12).setMarginTop(10));
            Table imgTable = new Table(UnitValue.createPercentArray(new float[]{1, 1})).useAllAvailableWidth();

            Cell cellAntes = new Cell();
            agregarImagenSegura(cellAntes, cotizacion.getImagenAntes(), "Antes");
            imgTable.addCell(cellAntes);

            Cell cellDespues = new Cell();
            agregarImagenSegura(cellDespues, cotizacion.getImagenDespues(), "Después");
            imgTable.addCell(cellDespues);

            document.add(imgTable);
        }*/

        
        // DETALLE DE COSTOS
        
        document.add(new Paragraph("DETALLE DE COSTOS").setBold().setFontSize(12).setMarginTop(10));
        Table detalleTable = new Table(UnitValue.createPercentArray(new float[]{1, 3, 2, 2})).useAllAvailableWidth();
        detalleTable.addCell(celdaHeader("CANTIDAD"));
        detalleTable.addCell(celdaHeader("DESCRIPCIÓN"));
        detalleTable.addCell(celdaHeader("COSTO UNITARIO"));
        detalleTable.addCell(celdaHeader("COSTO TOTAL"));

        if (cotizacion.getItems() != null && !cotizacion.getItems().isEmpty()) {
            for (ItemCotizacionDTO item : cotizacion.getItems()) {
                detalleTable.addCell(celdaNormal(String.valueOf(item.getCantidad()), TextAlignment.CENTER));
                Cell descCell = new Cell();
                descCell.add(new Paragraph(item.getDescripcion() != null ? item.getDescripcion() : "-"));

               /*  agregarImagenSegura(descCell, item.getImagenAntes(), "Antes");
                agregarImagenSegura(descCell, item.getImagenDespues(), "Después");
                */
                detalleTable.addCell(descCell);
                detalleTable.addCell(celdaNormal(String.format("Q%.2f", item.getPrecioUnitario()), TextAlignment.RIGHT));
                detalleTable.addCell(celdaNormal(String.format("Q%.2f", item.getTotalItem()), TextAlignment.RIGHT));
            }
            BigDecimal total = cotizacion.getItems().stream()
                    .map(ItemCotizacionDTO::getTotalItem)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Cell totalCell = new Cell(1, 3).add(new Paragraph("COSTO TOTAL").setBold());
            totalCell.setBackgroundColor(ColorConstants.YELLOW);
            totalCell.setTextAlignment(TextAlignment.RIGHT);
            detalleTable.addCell(totalCell);
            Cell totalValue = new Cell().add(new Paragraph(String.format("Q%.2f", total)).setBold());
            totalValue.setBackgroundColor(ColorConstants.YELLOW);
            totalValue.setTextAlignment(TextAlignment.RIGHT);
            detalleTable.addCell(totalValue);
        }
        document.add(detalleTable);

        
        // CONDICIONES
        
        document.add(new Paragraph("CONDICIONES").setBold().setFontSize(12).setMarginTop(10));
        com.itextpdf.layout.element.List listCond = new com.itextpdf.layout.element.List();
        int i = 1;
        if (condiciones != null)
            for (CondicionServicio c : condiciones) listCond.add(new ListItem(i++ + ". " + c.getDescripcion()));
        document.add(listCond);

        
        // MÉTODO DE PAGO + DATOS DEL PROYECTO
        
        Table pagosProyecto = new Table(UnitValue.createPercentArray(new float[]{1, 1})).useAllAvailableWidth();
        Cell pagoCell = new Cell();
        pagoCell.add(new Paragraph("MÉTODO DE PAGO").setBold().setFontSize(12));
        pagoCell.add(new Paragraph("Cuenta Monetaria en Quetzales, Banco Industrial, Asyste Corporación Tecnológica, S.A."));
        pagoCell.add(new Paragraph("3140030218").setBold());
        pagosProyecto.addCell(pagoCell);

        Cell proyectoCell = new Cell();
        proyectoCell.add(new Paragraph("DATOS DEL PROYECTO").setBold().setFontSize(12));
        proyectoCell.add(new Paragraph("Cotización No.: " + cotizacion.getCotizacionNo()));
        proyectoCell.add(new Paragraph("Asesor asignado: " + cotizacion.getAsesor()));
        proyectoCell.add(new Paragraph("Teléfono: " + cotizacion.getTelefono()));
        proyectoCell.add(new Paragraph("Correo: " + cotizacion.getCorreo()));
        proyectoCell.add(new Paragraph("Fecha de inicio: " + (cotizacion.getFechaInicio() != null ? cotizacion.getFechaInicio() : "")));
        pagosProyecto.addCell(proyectoCell);
        document.add(pagosProyecto);

        
        // OTROS ASPECTOS
        
        if (cotizacion.getAspectosConsiderar() != null && !cotizacion.getAspectosConsiderar().isEmpty()) {
            document.add(new Paragraph("OTROS ASPECTOS A CONSIDERAR").setBold().setFontSize(12).setMarginTop(10));
            Div aspectosDiv = new Div().setBorder(new SolidBorder(ColorConstants.BLACK, 1))
                    .setPadding(5).setMarginBottom(10);
            aspectosDiv.add(new Paragraph(cotizacion.getAspectosConsiderar()).setFontSize(10));
            document.add(aspectosDiv);
        }

        
        // CERRAR PDF
        
       document.close();
       /*  String userHome = System.getProperty("user.home");
        String downloadsPath = userHome + "/Downloads/cotizacion_" + cotizacion.getCotizacionNo() + ".pdf";

        try (FileOutputStream fos = new FileOutputStream(downloadsPath)) {
            fos.write(baos.toByteArray());
        } catch (IOException e) {
            e.printStackTrace(); // o maneja el error como necesites
        }*/

return baos.toByteArray();
}

    
    // MÉTODO SEGURO PARA AGREGAR IMÁGENES
    
    /*private static void agregarImagenSegura(Cell cell, String base64Img, String titulo) {
        PDFDebugHelper.guardarImagenBase64Temporal(base64Img, "Debug_" + titulo + ".png");

        if (base64Img == null || base64Img.isEmpty()) {
            System.out.println("Imagen '" + titulo + "' vacía o nula");
            cell.add(new Paragraph("(Imagen " + titulo + " vacía)").setFontSize(8));
            return;
        }

        // Eliminar prefijo tipo data:image si existe
        if (base64Img.startsWith("data:image")) {
            int commaIndex = base64Img.indexOf(',');
            if (commaIndex >= 0) {
                base64Img = base64Img.substring(commaIndex + 1);
            }
        }

        System.out.println("Procesando imagen '" + titulo + "' - longitud Base64: " + base64Img.length());
        System.out.println("Primeros 20 caracteres Base64: " + base64Img.substring(0, Math.min(20, base64Img.length())));

        try {
            byte[] imgBytes = Base64.getDecoder().decode(base64Img);
            System.out.println("Imagen '" + titulo + "' decodificada - tamaño en bytes: " + imgBytes.length);

            if (imgBytes.length > 0) {
                ImageData imageData = ImageDataFactory.create(imgBytes);
                Image img = new Image(imageData).scaleToFit(200, 200);
                cell.add(new Paragraph(titulo + ":").setBold().setFontSize(10));
                cell.add(img.setMarginTop(5));
                System.out.println("Imagen '" + titulo + "' agregada al PDF correctamente");
            } else {
                System.out.println("Imagen '" + titulo + "' vacía después de decodificar");
                cell.add(new Paragraph("(Imagen " + titulo + " vacía)").setFontSize(8));
            }
        } catch (Exception e) {
            System.out.println("Error al decodificar la imagen '" + titulo + "': " + e.getMessage());
            cell.add(new Paragraph("(Imagen " + titulo + " inválida)").setFontSize(8));
        }
    }*/

    
    // MÉTODOS DE CELDAS
    
    private static Cell celdaConBorde(String texto, TextAlignment align, boolean bold) {
        Paragraph p = new Paragraph(texto);
        if (bold) p.setBold();
        Cell cell = new Cell().add(p);
        cell.setTextAlignment(align);
        cell.setVerticalAlignment(VerticalAlignment.MIDDLE);
        cell.setBorder(Border.NO_BORDER);
        return cell;
    }

    private static Cell celdaHeader(String texto) {
        return new Cell().add(new Paragraph(texto).setBold())
                .setTextAlignment(TextAlignment.CENTER)
                .setBackgroundColor(ColorConstants.LIGHT_GRAY);
    }

    private static Cell celdaNormal(String texto, TextAlignment align) {
        return new Cell().add(new Paragraph(texto)).setTextAlignment(align);
    }
}
