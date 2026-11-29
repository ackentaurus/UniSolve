package com.unisolve.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.unisolve.config.AuthenticatedUser;
import com.unisolve.dto.*;
import com.unisolve.service.IncidenciaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/incidencias")
public class IncidenciaController {

    private final IncidenciaService incidenciaService;

    public IncidenciaController(IncidenciaService incidenciaService) {
        this.incidenciaService = incidenciaService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> crear(
            @Valid @ModelAttribute IncidenciaCreateRequest request,
            @RequestParam(value = "foto", required = false) MultipartFile foto,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        IncidenciaDetalleResponse creada = incidenciaService.crear(request, foto, authUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Incidencia registrada correctamente", creada));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<IncidenciaResponse>>> listar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String prioridad,
            @RequestParam(required = false) Integer idCategoria,
            @RequestParam(required = false) String q,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                incidenciaService.listar(estado, prioridad, idCategoria, q, authUser)
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> detalle(
            @PathVariable Integer id,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(incidenciaService.obtenerDetalle(id, authUser)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> editar(
            @PathVariable Integer id,
            @Valid @RequestBody IncidenciaUpdateRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Incidencia actualizada correctamente",
                incidenciaService.editar(id, request, authUser)
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancelar(
            @PathVariable Integer id,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        incidenciaService.cancelar(id, authUser);
        return ResponseEntity.ok(ApiResponse.ok("Incidencia cancelada correctamente", null));
    }

    @PatchMapping("/{id}/asignar")
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> asignar(
            @PathVariable Integer id,
            @Valid @RequestBody IncidenciaAsignarRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Área y prioridad asignadas correctamente",
                incidenciaService.asignarAreaYPrioridad(id, request, authUser)
        ));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> actualizarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody IncidenciaEstadoRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Estado actualizado correctamente",
                incidenciaService.actualizarEstado(id, request, authUser)
        ));
    }

    @PatchMapping("/{id}/cerrar")
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> cerrar(
            @PathVariable Integer id,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Incidencia cerrada correctamente",
                incidenciaService.cerrar(id, authUser)
        ));
    }

    @PatchMapping("/{id}/reabrir")
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> reabrir(
            @PathVariable Integer id,
            @Valid @RequestBody(required = false) IncidenciaReabrirRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                "Incidencia reabierta correctamente",
                incidenciaService.reabrir(id, request, authUser)
        ));
    }

    @PostMapping("/{id}/comentarios")
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> comentar(
            @PathVariable Integer id,
            @Valid @RequestBody ComentarioRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Comentario agregado correctamente",
                        incidenciaService.agregarComentario(id, request, authUser)));
    }
}
