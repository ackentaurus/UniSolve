package com.unisolve.dto;

import com.unisolve.entity.Area;

public record AreaResponse(
        Integer idArea,
        String nombre,
        Boolean activa
) {
    public static AreaResponse fromEntity(Area area) {
        return new AreaResponse(area.getIdArea(), area.getNombre(), area.getActiva());
    }
}
