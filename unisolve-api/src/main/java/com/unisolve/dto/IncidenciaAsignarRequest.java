package com.unisolve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record IncidenciaAsignarRequest(
        @NotNull(message = "El área es obligatoria")
        Integer idArea,

        @NotBlank(message = "La prioridad es obligatoria")
        String prioridad
) {
}
