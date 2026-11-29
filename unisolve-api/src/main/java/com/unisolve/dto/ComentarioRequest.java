package com.unisolve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComentarioRequest(
        @NotBlank(message = "El comentario no puede estar vacío")
        @Size(max = 600, message = "El comentario no puede superar los 600 caracteres")
        String texto
) {
}
