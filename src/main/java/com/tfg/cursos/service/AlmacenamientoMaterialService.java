package com.tfg.cursos.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class AlmacenamientoMaterialService {

    private static final long TAMANO_MAXIMO = 20L * 1024 * 1024;

    @Value("${app.archivos.materiales}")
    private String directorio;

    private Path carpeta() {
        return Paths.get(directorio).toAbsolutePath().normalize();
    }

    private Path resolver(String nombreArchivo) {
        Path ruta = carpeta().resolve(nombreArchivo).normalize();
        if (!ruta.startsWith(carpeta())) {
            throw new IllegalArgumentException("Ruta de archivo no válida.");
        }
        return ruta;
    }

    public String guardar(MultipartFile archivo) {

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("El archivo está vacío.");
        }

        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new IllegalArgumentException(
                    "El archivo supera el tamaño máximo de 20 MB.");
        }

        String nombreOriginal = archivo.getOriginalFilename();

        if (nombreOriginal == null ||
                !nombreOriginal.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Solo se permiten archivos PDF.");
        }

        try {
            byte[] cabecera;

            try (InputStream entrada = archivo.getInputStream()) {
                cabecera = entrada.readNBytes(5);
            }

            if (!new String(cabecera).equals("%PDF-")) {
                throw new IllegalArgumentException(
                        "El archivo no tiene un formato PDF válido.");
            }

            Files.createDirectories(carpeta());

            String nombreArchivo = UUID.randomUUID() + ".pdf";
            Path destino = resolver(nombreArchivo);

            try (InputStream entrada = archivo.getInputStream()) {
                Files.copy(entrada, destino);
            }

            return nombreArchivo;

        } catch (IOException e) {
            throw new IllegalStateException(
                    "No se ha podido guardar el archivo PDF.", e);
        }
    }

    /** Devuelve el PDF almacenado como recurso descargable. */
    public Resource cargar(String nombreArchivo) {
        try {
            Resource recurso = new UrlResource(resolver(nombreArchivo).toUri());
            if (!recurso.exists() || !recurso.isReadable()) {
                throw new IllegalStateException("El archivo no está disponible.");
            }
            return recurso;
        } catch (IOException e) {
            throw new IllegalStateException("No se ha podido leer el archivo.", e);
        }
    }

    public void eliminar(String nombreArchivo) {
        try {
            Files.deleteIfExists(resolver(nombreArchivo));
        } catch (IOException e) {
            throw new IllegalStateException("No se ha podido borrar el archivo.", e);
        }
    }
}
