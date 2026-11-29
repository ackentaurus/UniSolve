package com.unisolve.dto;

import java.time.LocalDateTime;
import java.util.List;
import com.unisolve.entity.Incidencia;

public record IncidenciaDetalleResponse(
        Integer idIncidencia,
        String titulo,
        String descripcion,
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
        LocalDateTime fechaCierre,
        SolucionResponse solucionVigente,
        List<SeguimientoResponse> seguimientos
) {
    public static IncidenciaDetalleResponse fromEntity(
            Incidencia inc,
            SolucionResponse solucionVigente,
            List<SeguimientoResponse> seguimientos
    ) {
        return new IncidenciaDetalleResponse(
                inc.getIdIncidencia(),
                inc.getTitulo(),
                inc.getDescripcion(),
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
                inc.getFechaCierre(),
                solucionVigente,
                seguimientos
        );
    }
}
