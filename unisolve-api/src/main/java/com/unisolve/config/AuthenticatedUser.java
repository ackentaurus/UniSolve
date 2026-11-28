package com.unisolve.config;

public record AuthenticatedUser(
        Integer idUsuario,
        String usuario,
        String rol,
        Integer idArea
) {
}
