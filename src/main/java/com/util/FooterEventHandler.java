package com.util;

import com.itextpdf.kernel.events.Event;
import com.itextpdf.kernel.events.IEventHandler;
import com.itextpdf.kernel.events.PdfDocumentEvent;
import com.itextpdf.kernel.geom.Rectangle;
import com.itextpdf.kernel.pdf.PdfPage;
import com.itextpdf.layout.Canvas;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.property.TextAlignment;

public class FooterEventHandler implements IEventHandler {

    @Override
    public void handleEvent(Event event) {
        PdfDocumentEvent docEvent = (PdfDocumentEvent) event;
        PdfPage page = docEvent.getPage();
        Rectangle pageSize = page.getPageSize();

        String footerText = "KM 12.5 Carretera al Salvador - Paseo San Sebastián S-4   "
                + "info@asyste.net   www.asyste.net";

        Canvas canvas = new Canvas(docEvent.getPage(), pageSize);
        Paragraph p = new Paragraph(footerText)
                .setFontSize(13)
                .setTextAlignment(TextAlignment.CENTER);

        canvas.showTextAligned(p,
                pageSize.getWidth() / 2, // centrado
                pageSize.getBottom() + 20, // posición Y fija
                TextAlignment.CENTER);

        canvas.close();
    }
}