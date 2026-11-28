package com.unisolve.dto;

import com.unisolve.entity.Categoria;

public record CategoriaResponse(
        Integer idCategoria,
        String nombre,
        Integer idAreaSugerida,
        String areaSugeridaNombre
) {
    public static CategoriaResponse fromEntity(Categoria categoria) {
        return new CategoriaResponse(
                categoria.getIdCategoria(),
                categoria.getNombre(),
                categoria.getAreaSugerida().getIdArea(),
                categoria.getAreaSugerida().getNombre()
        );
    }
}
