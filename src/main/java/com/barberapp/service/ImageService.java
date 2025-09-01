package com.barberapp.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;

@Service
public class ImageService {

    // Tamaño máximo del archivo en bytes (5MB)
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;

    // Dimensiones para redimensionar la imagen
    private static final int MAX_WIDTH = 400;
    private static final int MAX_HEIGHT = 400;

    public byte[] processImage(MultipartFile file) throws IOException {
        // Validar el archivo
        validateFile(file);

        // Convertir a BufferedImage
        BufferedImage originalImage = ImageIO.read(file.getInputStream());
        if (originalImage == null) {
            throw new IOException("No se pudo procesar la imagen");
        }

        // Redimensionar la imagen
        BufferedImage resizedImage = resizeImage(originalImage, MAX_WIDTH, MAX_HEIGHT);

        // Convertir a bytes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        String formatName = getImageFormat(file.getOriginalFilename());
        ImageIO.write(resizedImage, formatName, baos);

        return baos.toByteArray();
    }

    private void validateFile(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("El archivo está vacío");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IOException("El archivo es demasiado grande. Máximo 5MB permitido");
        }

        String contentType = file.getContentType();
        if (contentType == null || !isValidImageType(contentType)) {
            throw new IOException("Tipo de archivo no válido. Solo se permiten imágenes JPG, JPEG, PNG y GIF");
        }
    }

    private boolean isValidImageType(String contentType) {
        return contentType.equals("image/jpeg") ||
                contentType.equals("image/jpg") ||
                contentType.equals("image/png") ||
                contentType.equals("image/gif");
    }

    private String getImageFormat(String filename) {
        if (filename == null) return "jpg";

        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        switch (extension) {
            case "png":
                return "png";
            case "gif":
                return "gif";
            case "jpeg":
            case "jpg":
            default:
                return "jpg";
        }
    }

    private BufferedImage resizeImage(BufferedImage originalImage, int maxWidth, int maxHeight) {
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();

        // Calcular las nuevas dimensiones manteniendo la proporción
        double aspectRatio = (double) originalWidth / originalHeight;
        int newWidth, newHeight;

        if (originalWidth > originalHeight) {
            newWidth = Math.min(maxWidth, originalWidth);
            newHeight = (int) (newWidth / aspectRatio);
        } else {
            newHeight = Math.min(maxHeight, originalHeight);
            newWidth = (int) (newHeight * aspectRatio);
        }

        // Si la imagen ya es más pequeña, no redimensionar
        if (newWidth >= originalWidth && newHeight >= originalHeight) {
            return originalImage;
        }

        // Crear nueva imagen redimensionada
        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resizedImage.createGraphics();
        g2d.drawImage(originalImage.getScaledInstance(newWidth, newHeight, Image.SCALE_SMOOTH), 0, 0, null);
        g2d.dispose();

        return resizedImage;
    }

    public String getImageMimeType(byte[] imageData) {
        try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(imageData));
            if (image != null) {
                return "image/jpeg"; // Por defecto devolvemos JPEG
            }
        } catch (IOException e) {
            // Si hay error, devolvemos JPEG por defecto
        }
        return "image/jpeg";
    }
}