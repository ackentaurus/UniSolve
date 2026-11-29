package com.unisolve.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.unisolve.config.AuthenticatedUser;
import com.unisolve.dto.*;
import com.unisolve.entity.*;
import com.unisolve.exception.ApiException;
import com.unisolve.repository.*;

@Service
public class IncidenciaService {

    private final IncidenciaRepository incidenciaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final EstadoRepository estadoRepository;
    private final AreaRepository areaRepository;
    private final SolucionRepository solucionRepository;
    private final SeguimientoRepository seguimientoRepository;
    private final FileStorageService fileStorageService;

    public IncidenciaService(
            IncidenciaRepository incidenciaRepository,
            UsuarioRepository usuarioRepository,
            CategoriaRepository categoriaRepository,
            EstadoRepository estadoRepository,
            AreaRepository areaRepository,
            SolucionRepository solucionRepository,
            SeguimientoRepository seguimientoRepository,
            FileStorageService fileStorageService
    ) {
        this.incidenciaRepository = incidenciaRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.estadoRepository = estadoRepository;
        this.areaRepository = areaRepository;
        this.solucionRepository = solucionRepository;
        this.seguimientoRepository = seguimientoRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public IncidenciaDetalleResponse crear(
            IncidenciaCreateRequest request,
            MultipartFile foto,
            AuthenticatedUser authUser
    ) {
        Usuario reportador = buscarUsuario(authUser.idUsuario());
        Categoria categoria = buscarCategoria(request.idCategoria());
        Estado estadoPendiente = buscarEstado("PENDIENTE");
        Prioridad prioridad = parsePrioridadOpcional(request.prioridad());
        String fotoUrl = fileStorageService.guardarFotoIncidencia(foto);

        Incidencia inc = new Incidencia();
        inc.setUsuario(reportador);
        inc.setCategoria(categoria);
        inc.setEstado(estadoPendiente);
        inc.setTitulo(request.titulo().trim());
        inc.setDescripcion(request.descripcion().trim());
        inc.setUbicacion(request.ubicacion().trim());
        inc.setPrioridad(prioridad);
        inc.setFotoUrl(fotoUrl);

        Incidencia guardada = incidenciaRepository.save(inc);

        registrarSeguimiento(
                guardada,
                reportador,
                TipoEvento.CREACION,
                "Incidencia registrada",
                true,
                null,
                estadoPendiente
        );

        return construirDetalle(guardada);
    }

    @Transactional(readOnly = true)
    public List<IncidenciaResponse> listar(
            String estadoCodigo,
            String prioridad,
            Integer idCategoria,
            String busqueda,
            AuthenticatedUser authUser
    ) {
        String filtroEstado = estadoCodigo != null && !estadoCodigo.isBlank()
                ? estadoCodigo.trim().toUpperCase() : null;
        String filtroPrioridad = prioridad != null && !prioridad.isBlank()
                ? prioridad.trim().toUpperCase() : null;
        String filtroTexto = busqueda != null && !busqueda.isBlank()
                ? busqueda.trim().toLowerCase() : null;

        return incidenciaRepository.findAllByOrderByFechaRegistroDescIdIncidenciaDesc()
                .stream()
                .filter(inc -> puedeVer(inc, authUser))
                .filter(inc -> filtroEstado == null || inc.getEstado().getCodigo().equals(filtroEstado))
                .filter(inc -> filtroPrioridad == null || inc.getPrioridad().name().equals(filtroPrioridad))
                .filter(inc -> idCategoria == null || inc.getCategoria().getIdCategoria().equals(idCategoria))
                .filter(inc -> filtroTexto == null
                        || inc.getTitulo().toLowerCase().contains(filtroTexto)
                        || inc.getUbicacion().toLowerCase().contains(filtroTexto))
                .map(IncidenciaResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public IncidenciaDetalleResponse obtenerDetalle(Integer id, AuthenticatedUser authUser) {
        Incidencia inc = buscarIncidenciaDetalle(id);
        if (!puedeVer(inc, authUser)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso para ver esta incidencia");
        }
        return construirDetalle(inc);
    }

    @Transactional
    public IncidenciaDetalleResponse editar(
            Integer id,
            IncidenciaUpdateRequest request,
            AuthenticatedUser authUser
    ) {
        Incidencia inc = buscarIncidenciaDetalle(id);
        validarPermisoEdicionOCancelacion(inc, authUser);

        Categoria categoria = buscarCategoria(request.idCategoria());
        Usuario actor = buscarUsuario(authUser.idUsuario());

        inc.setTitulo(request.titulo().trim());
        inc.setDescripcion(request.descripcion().trim());
        inc.setCategoria(categoria);
        inc.setUbicacion(request.ubicacion().trim());

        Incidencia actualizada = incidenciaRepository.save(inc);

        registrarSeguimiento(
                actualizada,
                actor,
                TipoEvento.EDICION,
                "Incidencia editada",
                true,
                null,
                null
        );

        return construirDetalle(actualizada);
    }

    @Transactional
    public void cancelar(Integer id, AuthenticatedUser authUser) {
        Incidencia inc = buscarIncidenciaDetalle(id);
        validarPermisoEdicionOCancelacion(inc, authUser);

        String fotoUrl = inc.getFotoUrl();
        incidenciaRepository.delete(inc);
        fileStorageService.eliminarFoto(fotoUrl);
    }

    @Transactional
    public IncidenciaDetalleResponse asignarAreaYPrioridad(
            Integer id,
            IncidenciaAsignarRequest request,
            AuthenticatedUser authUser
    ) {
        if (!"ADMIN".equals(authUser.rol())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo el administrador puede asignar área y prioridad");
        }

        Incidencia inc = buscarIncidenciaDetalle(id);
        Area area = areaRepository.findById(request.idArea())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Área no encontrada"));
        if (!Boolean.TRUE.equals(area.getActiva())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El área seleccionada está inactiva");
        }

        Prioridad prioridad = parsePrioridadObligatoria(request.prioridad());
        Usuario admin = buscarUsuario(authUser.idUsuario());

        inc.setArea(area);
        inc.setPrioridad(prioridad);
        Incidencia guardada = incidenciaRepository.save(inc);

        registrarSeguimiento(
                guardada,
                admin,
                TipoEvento.ASIGNACION,
                "Asignada al área " + area.getNombre() + " con prioridad " + prioridad.name(),
                true,
                null,
                null
        );

        return construirDetalle(guardada);
    }

    @Transactional
    public IncidenciaDetalleResponse actualizarEstado(
            Integer id,
            IncidenciaEstadoRequest request,
            AuthenticatedUser authUser
    ) {
        Incidencia inc = buscarIncidenciaDetalle(id);
        String rol = authUser.rol();

        if (!"ADMIN".equals(rol) && !"AREA".equals(rol)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso para actualizar el estado");
        }

        if ("AREA".equals(rol)) {
            if (authUser.idArea() == null || inc.getArea() == null
                    || !inc.getArea().getIdArea().equals(authUser.idArea())) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Esta incidencia no está asignada a tu área");
            }
        }

        String codigoDestino = request.estadoCodigo().trim().toUpperCase();
        if ("AREA".equals(rol) && !"EN_PROCESO".equals(codigoDestino) && !"RESUELTA".equals(codigoDestino)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "El área responsable solo puede cambiar el estado a EN_PROCESO o RESUELTA"
            );
        }

        Estado estadoAnterior = inc.getEstado();
        Estado estadoNuevo = buscarEstado(codigoDestino);
        Usuario actor = buscarUsuario(authUser.idUsuario());

        if ("RESUELTA".equals(codigoDestino)) {
            if (request.solucionTexto() == null || request.solucionTexto().isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Debes registrar la solución técnica al resolver");
            }
            desactivarSolucionVigente(inc.getIdIncidencia());

            Solucion sol = new Solucion();
            sol.setIncidencia(inc);
            sol.setUsuario(actor);
            sol.setTexto(request.solucionTexto().trim());
            sol.setVigente(true);
            sol.setIncidenciaVigente(inc.getIdIncidencia());
            solucionRepository.save(sol);
        }

        inc.setEstado(estadoNuevo);
        if ("CERRADA".equals(codigoDestino)) {
            inc.setFechaCierre(LocalDateTime.now());
        } else {
            inc.setFechaCierre(null);
        }

        Incidencia guardada = incidenciaRepository.save(inc);

        TipoEvento evento = "RESUELTA".equals(codigoDestino)
                ? TipoEvento.SOLUCION
                : TipoEvento.CAMBIO_ESTADO;
        String detalle = "RESUELTA".equals(codigoDestino)
                ? "Solución registrada: " + request.solucionTexto().trim()
                : "Estado actualizado de " + estadoAnterior.getNombre() + " a " + estadoNuevo.getNombre();

        registrarSeguimiento(guardada, actor, evento, detalle, true, estadoAnterior, estadoNuevo);
        return construirDetalle(guardada);
    }

    @Transactional
    public IncidenciaDetalleResponse cerrar(Integer id, AuthenticatedUser authUser) {
        Incidencia inc = buscarIncidenciaDetalle(id);
        validarPermisoCierreOReapertura(inc, authUser);

        Estado estadoAnterior = inc.getEstado();
        Estado estadoCerrada = buscarEstado("CERRADA");
        Usuario actor = buscarUsuario(authUser.idUsuario());

        inc.setEstado(estadoCerrada);
        inc.setFechaCierre(LocalDateTime.now());
        Incidencia guardada = incidenciaRepository.save(inc);

        registrarSeguimiento(
                guardada,
                actor,
                TipoEvento.CIERRE,
                "Incidencia validada y cerrada",
                true,
                estadoAnterior,
                estadoCerrada
        );

        return construirDetalle(guardada);
    }

    @Transactional
    public IncidenciaDetalleResponse reabrir(
            Integer id,
            IncidenciaReabrirRequest request,
            AuthenticatedUser authUser
    ) {
        Incidencia inc = buscarIncidenciaDetalle(id);
        validarPermisoCierreOReapertura(inc, authUser);

        Estado estadoAnterior = inc.getEstado();
        Estado estadoEnProceso = buscarEstado("EN_PROCESO");
        Usuario actor = buscarUsuario(authUser.idUsuario());

        desactivarSolucionVigente(inc.getIdIncidencia());
        inc.setEstado(estadoEnProceso);
        inc.setFechaCierre(null);
        Incidencia guardada = incidenciaRepository.save(inc);

        String motivo = (request != null && request.motivo() != null && !request.motivo().isBlank())
                ? "Incidencia reabierta: " + request.motivo().trim()
                : "Incidencia reabierta por falta de conformidad";

        registrarSeguimiento(
                guardada,
                actor,
                TipoEvento.REAPERTURA,
                motivo,
                true,
                estadoAnterior,
                estadoEnProceso
        );

        return construirDetalle(guardada);
    }

    @Transactional
    public IncidenciaDetalleResponse agregarComentario(
            Integer id,
            ComentarioRequest request,
            AuthenticatedUser authUser
    ) {
        Incidencia inc = buscarIncidenciaDetalle(id);
        if (!puedeVer(inc, authUser)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "No tienes permiso para comentar en esta incidencia");
        }
        if (!"ADMIN".equals(authUser.rol()) && "CERRADA".equals(inc.getEstado().getCodigo())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No se puede comentar en una incidencia cerrada");
        }

        Usuario actor = buscarUsuario(authUser.idUsuario());
        registrarSeguimiento(
                inc,
                actor,
                TipoEvento.COMENTARIO,
                request.texto().trim(),
                false,
                null,
                null
        );

        return construirDetalle(inc);
    }

    private boolean puedeVer(Incidencia inc, AuthenticatedUser user) {
        String rol = user.rol();
        if ("ADMIN".equals(rol)) {
            return true;
        }
        boolean esDueno = inc.getUsuario().getIdUsuario().equals(user.idUsuario());
        if ("ESTUDIANTE".equals(rol)) {
            return esDueno;
        }
        if ("DOCENTE".equals(rol)) {
            return esDueno || "ESTUDIANTE".equals(inc.getUsuario().getRol().getCodigo());
        }
        if ("AREA".equals(rol)) {
            return esDueno || (user.idArea() != null && inc.getArea() != null
                    && inc.getArea().getIdArea().equals(user.idArea()));
        }
        return false;
    }

    private void validarPermisoEdicionOCancelacion(Incidencia inc, AuthenticatedUser user) {
        if ("ADMIN".equals(user.rol())) {
            return;
        }
        boolean esDueno = inc.getUsuario().getIdUsuario().equals(user.idUsuario());
        if (!esDueno) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo puedes editar o cancelar tus propias incidencias");
        }
        if (!"PENDIENTE".equals(inc.getEstado().getCodigo())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Solo puedes editar o cancelar incidencias pendientes");
        }
    }

    private void validarPermisoCierreOReapertura(Incidencia inc, AuthenticatedUser user) {
        if (!"RESUELTA".equals(inc.getEstado().getCodigo())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Solo se puede cerrar o reabrir una incidencia resuelta");
        }
        if ("ADMIN".equals(user.rol())) {
            return;
        }
        if (!inc.getUsuario().getIdUsuario().equals(user.idUsuario())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo el usuario reportador o el administrador puede hacerlo");
        }
    }

    private void desactivarSolucionVigente(Integer idIncidencia) {
        solucionRepository.findByIncidenciaIdIncidenciaAndVigenteTrue(idIncidencia)
                .ifPresent(sol -> {
                    sol.setVigente(false);
                    sol.setIncidenciaVigente(null);
                    solucionRepository.saveAndFlush(sol);
                });
    }

    private void registrarSeguimiento(
            Incidencia inc,
            Usuario actor,
            TipoEvento tipo,
            String texto,
            boolean esSistema,
            Estado estadoAnterior,
            Estado estadoNuevo
    ) {
        Seguimiento seg = new Seguimiento();
        seg.setIncidencia(inc);
        seg.setUsuario(actor);
        seg.setTipoEvento(tipo);
        seg.setRolAutor(actor.getRol().getNombre());
        seg.setTexto(texto);
        seg.setEsSistema(esSistema);
        seg.setEstadoAnterior(estadoAnterior);
        seg.setEstadoNuevo(estadoNuevo);
        seguimientoRepository.save(seg);
    }

    private IncidenciaDetalleResponse construirDetalle(Incidencia inc) {
        SolucionResponse solucion = solucionRepository
                .findByIncidenciaIdIncidenciaAndVigenteTrue(inc.getIdIncidencia())
                .map(SolucionResponse::fromEntity)
                .orElse(null);

        List<SeguimientoResponse> seguimientos = seguimientoRepository
                .findByIncidenciaIdIncidenciaOrderByFechaAscIdSeguimientoAsc(inc.getIdIncidencia())
                .stream()
                .map(SeguimientoResponse::fromEntity)
                .toList();

        return IncidenciaDetalleResponse.fromEntity(inc, solucion, seguimientos);
    }

    private Incidencia buscarIncidenciaDetalle(Integer id) {
        return incidenciaRepository.findWithDetalleByIdIncidencia(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Incidencia no encontrada"));
    }

    private Usuario buscarUsuario(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    private Categoria buscarCategoria(Integer idCategoria) {
        return categoriaRepository.findById(idCategoria)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Categoría no encontrada"));
    }

    private Estado buscarEstado(String codigo) {
        return estadoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Estado no válido: " + codigo));
    }

    private Prioridad parsePrioridadOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return Prioridad.MEDIA;
        }
        return parsePrioridadObligatoria(valor);
    }

    private Prioridad parsePrioridadObligatoria(String valor) {
        try {
            return Prioridad.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Prioridad no válida (usa BAJA, MEDIA o ALTA)");
        }
    }
}
