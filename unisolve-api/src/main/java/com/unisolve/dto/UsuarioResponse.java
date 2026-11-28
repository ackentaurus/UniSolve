package com.unisolve.dto;

import com.unisolve.entity.Usuario;

public record UsuarioResponse(
        Integer idUsuario,
        String usuario,
        String nombre,
        String rolCodigo,
        String rolNombre,
        Integer idArea,
        String areaNombre,
        Boolean activo
) {
    public static UsuarioResponse fromEntity(Usuario u) {
        return new UsuarioResponse(
                u.getIdUsuario(),
                u.getUsuario(),
                u.getNombre(),
                u.getRol().getCodigo(),
                u.getRol().getNombre(),
                u.getArea() != null ? u.getArea().getIdArea() : null,
                u.getArea() != null ? u.getArea().getNombre() : null,
                u.getActivo()
        );
    }
}
