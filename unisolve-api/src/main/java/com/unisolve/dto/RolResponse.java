package com.unisolve.dto;

import com.unisolve.entity.Rol;

public record RolResponse(
        Integer idRol,
        String codigo,
        String nombre
) {
    public static RolResponse fromEntity(Rol rol) {
        return new RolResponse(rol.getIdRol(), rol.getCodigo(), rol.getNombre());
    }
}
