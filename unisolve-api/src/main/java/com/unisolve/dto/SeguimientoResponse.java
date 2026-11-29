package com.unisolve.dto;

import java.time.LocalDateTime;
import com.unisolve.entity.Seguimiento;

public record SeguimientoResponse(
        Integer idSeguimiento,
        String tipoEvento,
        String autorNombre,
        String rolAutor,
        String texto,
        Boolean esSistema,
        String estadoAnterior,
        String estadoNuevo,
        LocalDateTime fecha
) {
    public static SeguimientoResponse fromEntity(Seguimiento s) {
        return new SeguimientoResponse(
                s.getIdSeguimiento(),
                s.getTipoEvento().name(),
                s.getUsuario().getNombre(),
                s.getRolAutor(),
                s.getTexto(),
                s.getEsSistema(),
                s.getEstadoAnterior() != null ? s.getEstadoAnterior().getNombre() : null,
                s.getEstadoNuevo() != null ? s.getEstadoNuevo().getNombre() : null,
                s.getFecha()
        );
    }
}
