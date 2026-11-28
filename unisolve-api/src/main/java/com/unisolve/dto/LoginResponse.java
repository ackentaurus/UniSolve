package com.unisolve.dto;

public record LoginResponse(
        String token,
        String tipo,
        UsuarioResponse usuario
) {
}
