package com.unisolve.dto;

import java.time.LocalDateTime;
import com.unisolve.entity.Incidencia;

public record IncidenciaResponse(
        Integer idIncidencia,
        String titulo,
        Integer idCategoria,
        String categoriaNombre,
        String estadoCodigo,
        String estadoNombre,
        String prioridad,
        String ubicacion,
        String fotoUrl,
        Integer idUsuario,
        String reportadorNombre,
        String reportadorRol,
        Integer idArea,
        String areaNombre,
        LocalDateTime fechaRegistro,
        LocalDateTime fechaActualizacion,
        LocalDateTime fechaCierre
) {
    public static IncidenciaResponse fromEntity(Incidencia inc) {
        return new IncidenciaResponse(
                inc.getIdIncidencia(),
                inc.getTitulo(),
                inc.getCategoria().getIdCategoria(),
                inc.getCategoria().getNombre(),
                inc.getEstado().getCodigo(),
                inc.getEstado().getNombre(),
                inc.getPrioridad().name(),
                inc.getUbicacion(),
                inc.getFotoUrl(),
                inc.getUsuario().getIdUsuario(),
                inc.getUsuario().getNombre(),
                inc.getUsuario().getRol().getCodigo(),
                inc.getArea() != null ? inc.getArea().getIdArea() : null,
                inc.getArea() != null ? inc.getArea().getNombre() : null,
                inc.getFechaRegistro(),
                inc.getFechaActualizacion(),
                inc.getFechaCierre()
        );
    }
}
