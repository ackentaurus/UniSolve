package com.unisolve.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.unisolve.exception.ApiException;

@Service
public class FileStorageService {

    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of("jpg", "jpeg", "png", "webp");
    private final Path carpetaIncidencias = Paths.get("uploads", "incidencias").toAbsolutePath().normalize();

    public String guardarFotoIncidencia(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            return null;
        }

        String nombreOriginal = archivo.getOriginalFilename();
        String extension = extraerExtension(nombreOriginal);

        if (!EXTENSIONES_PERMITIDAS.contains(extension)) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Formato de imagen no permitido. Usa jpg, jpeg, png o webp"
            );
        }

        try {
            Files.createDirectories(carpetaIncidencias);
            String nombreUnico = UUID.randomUUID() + "." + extension;
            Path destino = carpetaIncidencias.resolve(nombreUnico);
            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/incidencias/" + nombreUnico;
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar la imagen de evidencia");
        }
    }

    public void eliminarFoto(String fotoUrl) {
        if (fotoUrl == null || !fotoUrl.startsWith("/uploads/incidencias/")) {
            return;
        }
        try {
            String nombreArchivo = fotoUrl.substring("/uploads/incidencias/".length());
            Path objetivo = carpetaIncidencias.resolve(nombreArchivo).normalize();
            if (objetivo.startsWith(carpetaIncidencias)) {
                Files.deleteIfExists(objetivo);
            }
        } catch (IOException ignored) {
        }
    }

    private String extraerExtension(String nombreArchivo) {
        if (nombreArchivo == null || !nombreArchivo.contains(".")) {
            return "";
        }
        int indice = nombreArchivo.lastIndexOf('.');
        return nombreArchivo.substring(indice + 1).toLowerCase();
    }
}
