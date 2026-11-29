package com.unisolve.dto;

import jakarta.validation.constraints.Size;

public record IncidenciaReabrirRequest(
        @Size(max = 500, message = "El motivo no puede superar los 500 caracteres")
        String motivo
) {
}
