package com.unisolve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record IncidenciaCreateRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 80, message = "El título no puede superar los 80 caracteres")
        String titulo,

        @NotBlank(message = "La descripción es obligatoria")
        String descripcion,

        @NotNull(message = "La categoría es obligatoria")
        Integer idCategoria,

        @NotBlank(message = "La ubicación es obligatoria")
        @Size(max = 120, message = "La ubicación no puede superar los 120 caracteres")
        String ubicacion,

        String prioridad
) {
}
