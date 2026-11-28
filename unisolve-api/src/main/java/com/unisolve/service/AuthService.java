package com.unisolve.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.unisolve.config.AuthenticatedUser;
import com.unisolve.config.JwtService;
import com.unisolve.dto.LoginRequest;
import com.unisolve.dto.LoginResponse;
import com.unisolve.dto.RegistroRequest;
import com.unisolve.dto.UsuarioResponse;
import com.unisolve.entity.Rol;
import com.unisolve.entity.Usuario;
import com.unisolve.exception.ApiException;
import com.unisolve.repository.RolRepository;
import com.unisolve.repository.UsuarioRepository;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByUsuario(request.usuario().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos"));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "La cuenta se encuentra desactivada");
        }

        if (!passwordEncoder.matches(request.clave(), usuario.getClaveHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos");
        }

        String token = jwtService.generarToken(usuario);
        return new LoginResponse(token, "Bearer", UsuarioResponse.fromEntity(usuario));
    }

    @Transactional
    public LoginResponse registrar(RegistroRequest request) {
        String usuarioLimpio = request.usuario().trim();
        String rolCodigo = request.rolCodigo().trim().toUpperCase();

        if (!rolCodigo.equals("ESTUDIANTE") && !rolCodigo.equals("DOCENTE")) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Solo se permite el registro público con rol ESTUDIANTE o DOCENTE"
            );
        }

        if (usuarioRepository.existsByUsuario(usuarioLimpio)) {
            throw new ApiException(HttpStatus.CONFLICT, "El nombre de usuario ya está registrado");
        }

        Rol rol = rolRepository.findByCodigo(rolCodigo)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Rol no encontrado: " + rolCodigo));

        Usuario nuevo = new Usuario();
        nuevo.setUsuario(usuarioLimpio);
        nuevo.setNombre(request.nombre().trim());
        nuevo.setClaveHash(passwordEncoder.encode(request.clave()));
        nuevo.setRol(rol);
        nuevo.setArea(null);
        nuevo.setActivo(true);

        Usuario guardado = usuarioRepository.save(nuevo);
        String token = jwtService.generarToken(guardado);
        return new LoginResponse(token, "Bearer", UsuarioResponse.fromEntity(guardado));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse perfilActual(AuthenticatedUser authUser) {
        if (authUser == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "No autenticado");
        }
        Usuario usuario = usuarioRepository.findByUsuario(authUser.usuario())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        return UsuarioResponse.fromEntity(usuario);
    }
}
