package com.unisolve.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.unisolve.config.AuthenticatedUser;
import com.unisolve.dto.UsuarioCreateRequest;
import com.unisolve.dto.UsuarioEstadoRequest;
import com.unisolve.dto.UsuarioResponse;
import com.unisolve.dto.UsuarioUpdateRequest;
import com.unisolve.entity.Area;
import com.unisolve.entity.Rol;
import com.unisolve.entity.Usuario;
import com.unisolve.exception.ApiException;
import com.unisolve.repository.AreaRepository;
import com.unisolve.repository.RolRepository;
import com.unisolve.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final AreaRepository areaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            AreaRepository areaRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.areaRepository = areaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAllByOrderByIdUsuarioAsc()
                .stream()
                .map(UsuarioResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse obtenerPorId(Integer id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return UsuarioResponse.fromEntity(usuario);
    }

    @Transactional
    public UsuarioResponse crear(UsuarioCreateRequest request) {
        String username = request.usuario().trim();
        if (usuarioRepository.existsByUsuario(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "El nombre de usuario ya está registrado");
        }

        Rol rol = buscarRol(request.rolCodigo());
        Area area = resolverArea(rol, request.idArea());

        Usuario nuevo = new Usuario();
        nuevo.setUsuario(username);
        nuevo.setNombre(request.nombre().trim());
        nuevo.setClaveHash(passwordEncoder.encode(request.clave()));
        nuevo.setRol(rol);
        nuevo.setArea(area);
        nuevo.setActivo(true);

        return UsuarioResponse.fromEntity(usuarioRepository.save(nuevo));
    }

    @Transactional
    public UsuarioResponse actualizar(Integer id, UsuarioUpdateRequest request) {
        Usuario existente = usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        Rol rol = buscarRol(request.rolCodigo());
        Area area = resolverArea(rol, request.idArea());

        existente.setNombre(request.nombre().trim());
        existente.setRol(rol);
        existente.setArea(area);

        if (request.clave() != null && !request.clave().isBlank()) {
            existente.setClaveHash(passwordEncoder.encode(request.clave()));
        }

        return UsuarioResponse.fromEntity(usuarioRepository.save(existente));
    }

    @Transactional
    public UsuarioResponse cambiarEstado(Integer id, UsuarioEstadoRequest request, AuthenticatedUser authUser) {
        if (authUser != null && id.equals(authUser.idUsuario()) && !Boolean.TRUE.equals(request.activo())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No puedes desactivar tu propia cuenta");
        }

        Usuario existente = usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        existente.setActivo(request.activo());
        return UsuarioResponse.fromEntity(usuarioRepository.save(existente));
    }

    private Rol buscarRol(String rolCodigo) {
        String codigo = rolCodigo.trim().toUpperCase();
        return rolRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Rol no válido: " + codigo));
    }

    private Area resolverArea(Rol rol, Integer idArea) {
        if (!"AREA".equals(rol.getCodigo())) {
            return null;
        }
        if (idArea == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debes indicar un área para el rol AREA");
        }
        Area area = areaRepository.findById(idArea)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Área no encontrada"));
        if (!Boolean.TRUE.equals(area.getActiva())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El área seleccionada está inactiva");
        }
        return area;
    }
}
