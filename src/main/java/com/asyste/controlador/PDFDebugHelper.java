package com.asyste.controlador;

import java.io.FileOutputStream;
import java.util.Base64;

public class PDFDebugHelper {

    /**
     * Guarda temporalmente una imagen Base64 en la carpeta Descargas del usuario.
     * Sirve para depurar imágenes antes de agregarlas al PDF.
     * @param base64Img Base64 de la imagen
     * @param nombreArchivo Nombre del archivo final (Ej: "Antes.png")
     */
    public static void guardarImagenBase64Temporal(String base64Img, String nombreArchivo) {
        if (base64Img == null || base64Img.isEmpty()) {
            System.out.println("Base64 de " + nombreArchivo + " está vacío o nulo.");
            return;
        }

        // Eliminar prefijo tipo data:image si existe
        if (base64Img.startsWith("data:image")) {
            int commaIndex = base64Img.indexOf(',');
            if (commaIndex >= 0) {
                base64Img = base64Img.substring(commaIndex + 1);
            }
        }

        try {
            byte[] imgBytes = Base64.getDecoder().decode(base64Img);
            if (imgBytes.length == 0) {
                System.out.println("Imagen " + nombreArchivo + " decodificada está vacía.");
                return;
            }

            // Guardar archivo temporal en Downloads
            String userHome = System.getProperty("user.home");
            String filePath = userHome + "/Downloads/" + nombreArchivo;
            try (FileOutputStream fos = new FileOutputStream(filePath)) {
                fos.write(imgBytes);
            }

            System.out.println("Imagen " + nombreArchivo + " guardada correctamente en: " + filePath
                    + " (Bytes: " + imgBytes.length + ")");

        } catch (Exception e) {
            System.out.println("Error al decodificar o guardar la imagen " + nombreArchivo + ": " + e.getMessage());
        }
    }
}
