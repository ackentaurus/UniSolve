package com.unisolve.dto;

import com.unisolve.entity.Estado;

public record EstadoResponse(
        Integer idEstado,
        String codigo,
        String nombre,
        Integer orden
) {
    public static EstadoResponse fromEntity(Estado estado) {
        return new EstadoResponse(
                estado.getIdEstado(),
                estado.getCodigo(),
                estado.getNombre(),
                estado.getOrden()
        );
    }
}
