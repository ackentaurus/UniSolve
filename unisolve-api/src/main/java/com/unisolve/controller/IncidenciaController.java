package com.unisolve.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import com.unisolve.config.AuthenticatedUser;
import com.unisolve.dto.*;
import com.unisolve.service.IncidenciaService;
import com.unisolve.service.IncidenciaSseService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/incidencias")
public class IncidenciaController {

    private final IncidenciaService incidenciaService;
    private final IncidenciaSseService incidenciaSseService;

    public IncidenciaController(IncidenciaService incidenciaService, IncidenciaSseService incidenciaSseService) {
        this.incidenciaService = incidenciaService;
        this.incidenciaSseService = incidenciaSseService;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        return incidenciaSseService.suscribir();
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> crear(
            @Valid @ModelAttribute IncidenciaCreateRequest request,
            @RequestParam(value = "foto", required = false) MultipartFile foto,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        IncidenciaDetalleResponse creada = incidenciaService.crear(request, foto, authUser);
        notificar("CREADA", creada);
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
        IncidenciaDetalleResponse actualizada = incidenciaService.editar(id, request, authUser);
        notificar("EDITADA", actualizada);
        return ResponseEntity.ok(ApiResponse.ok("Incidencia actualizada correctamente", actualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancelar(
            @PathVariable Integer id,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        incidenciaService.cancelar(id, authUser);
        incidenciaSseService.notificarCambio("CANCELADA", id, "", "Cancelada");
        return ResponseEntity.ok(ApiResponse.ok("Incidencia cancelada correctamente", null));
    }

    @PatchMapping("/{id}/asignar")
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> asignar(
            @PathVariable Integer id,
            @Valid @RequestBody IncidenciaAsignarRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        IncidenciaDetalleResponse actualizada = incidenciaService.asignarAreaYPrioridad(id, request, authUser);
        notificar("ASIGNADA", actualizada);
        return ResponseEntity.ok(ApiResponse.ok("Área y prioridad asignadas correctamente", actualizada));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> actualizarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody IncidenciaEstadoRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        IncidenciaDetalleResponse actualizada = incidenciaService.actualizarEstado(id, request, authUser);
        notificar("ESTADO_ACTUALIZADO", actualizada);
        return ResponseEntity.ok(ApiResponse.ok("Estado actualizado correctamente", actualizada));
    }

    @PatchMapping("/{id}/cerrar")
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> cerrar(
            @PathVariable Integer id,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        IncidenciaDetalleResponse actualizada = incidenciaService.cerrar(id, authUser);
        notificar("CERRADA", actualizada);
        return ResponseEntity.ok(ApiResponse.ok("Incidencia cerrada correctamente", actualizada));
    }

    @PatchMapping("/{id}/reabrir")
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> reabrir(
            @PathVariable Integer id,
            @Valid @RequestBody(required = false) IncidenciaReabrirRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        IncidenciaDetalleResponse actualizada = incidenciaService.reabrir(id, request, authUser);
        notificar("REABIERTA", actualizada);
        return ResponseEntity.ok(ApiResponse.ok("Incidencia reabierta correctamente", actualizada));
    }

    @PostMapping("/{id}/comentarios")
    public ResponseEntity<ApiResponse<IncidenciaDetalleResponse>> comentar(
            @PathVariable Integer id,
            @Valid @RequestBody ComentarioRequest request,
            @AuthenticationPrincipal AuthenticatedUser authUser
    ) {
        IncidenciaDetalleResponse actualizada = incidenciaService.agregarComentario(id, request, authUser);
        notificar("COMENTADA", actualizada);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse<>(201, "Comentario agregado correctamente", actualizada));
    }

    private void notificar(String accion, IncidenciaDetalleResponse detalle) {
        incidenciaSseService.notificarCambio(
                accion,
                detalle.idIncidencia(),
                detalle.titulo(),
                detalle.estadoNombre()
        );
    }
}
