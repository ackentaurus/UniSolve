package com.unisolve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record IncidenciaEstadoRequest(
        @NotBlank(message = "El código de estado es obligatorio")
        String estadoCodigo,

        @Size(max = 500, message = "La solución no puede superar los 500 caracteres")
        String solucionTexto
) {
}
