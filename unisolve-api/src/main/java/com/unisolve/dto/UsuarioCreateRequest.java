package com.unisolve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioCreateRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Size(max = 20, message = "El usuario no puede superar los 20 caracteres")
        String usuario,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 60, message = "El nombre no puede superar los 60 caracteres")
        String nombre,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 4, max = 60, message = "La contraseña debe tener entre 4 y 60 caracteres")
        String clave,

        @NotBlank(message = "El rol es obligatorio")
        String rolCodigo,

        Integer idArea
) {
}
