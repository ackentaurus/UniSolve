package com.unisolve.controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.unisolve.dto.ApiResponse;
import com.unisolve.dto.AreaResponse;
import com.unisolve.dto.CategoriaResponse;
import com.unisolve.dto.EstadoResponse;
import com.unisolve.dto.RolResponse;
import com.unisolve.service.CatalogoService;

@RestController
@RequestMapping("/api/catalogos")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/roles")
    public ResponseEntity<ApiResponse<List<RolResponse>>> listarRoles() {
        return ResponseEntity.ok(ApiResponse.ok(catalogoService.listarRoles()));
    }

    @GetMapping("/areas")
    public ResponseEntity<ApiResponse<List<AreaResponse>>> listarAreas() {
        return ResponseEntity.ok(ApiResponse.ok(catalogoService.listarAreasActivas()));
    }

    @GetMapping("/estados")
    public ResponseEntity<ApiResponse<List<EstadoResponse>>> listarEstados() {
        return ResponseEntity.ok(ApiResponse.ok(catalogoService.listarEstados()));
    }

    @GetMapping("/categorias")
    public ResponseEntity<ApiResponse<List<CategoriaResponse>>> listarCategorias() {
        return ResponseEntity.ok(ApiResponse.ok(catalogoService.listarCategorias()));
    }
}
