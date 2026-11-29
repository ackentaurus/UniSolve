package com.unisolve.dto;

import java.time.LocalDateTime;
import com.unisolve.entity.Solucion;

public record SolucionResponse(
        Integer idSolucion,
        String texto,
        String autorNombre,
        Boolean vigente,
        LocalDateTime fecha
) {
    public static SolucionResponse fromEntity(Solucion solucion) {
        return new SolucionResponse(
                solucion.getIdSolucion(),
                solucion.getTexto(),
                solucion.getUsuario().getNombre(),
                solucion.getVigente(),
                solucion.getFecha()
        );
    }
}
