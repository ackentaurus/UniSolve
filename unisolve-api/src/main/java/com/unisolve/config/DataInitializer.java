package com.unisolve.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.unisolve.entity.Area;
import com.unisolve.entity.Rol;
import com.unisolve.entity.Usuario;
import com.unisolve.repository.AreaRepository;
import com.unisolve.repository.RolRepository;
import com.unisolve.repository.UsuarioRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final AreaRepository areaRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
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

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        Rol rolEstudiante = rolRepository.findByCodigo("ESTUDIANTE")
                .orElseThrow(() -> new IllegalStateException("Falta el rol ESTUDIANTE en BD"));
        Rol rolDocente = rolRepository.findByCodigo("DOCENTE")
                .orElseThrow(() -> new IllegalStateException("Falta el rol DOCENTE en BD"));
        Rol rolAdmin = rolRepository.findByCodigo("ADMIN")
                .orElseThrow(() -> new IllegalStateException("Falta el rol ADMIN en BD"));
        Rol rolArea = rolRepository.findByCodigo("AREA")
                .orElseThrow(() -> new IllegalStateException("Falta el rol AREA en BD"));

        Area mantenimiento = areaRepository.findByNombre("Mantenimiento")
                .orElseThrow(() -> new IllegalStateException("Falta el área Mantenimiento en BD"));

        String clavePorDefecto = passwordEncoder.encode("1234");

        crearUsuario("estudiante", "Piero Garibay (Estudiante)", clavePorDefecto, rolEstudiante, null);
        crearUsuario("docente", "Maria Laura (Docente)", clavePorDefecto, rolDocente, null);
        crearUsuario("admin", "Administrador UniSolve", clavePorDefecto, rolAdmin, null);
        crearUsuario("area", "Soporte Mantenimiento", clavePorDefecto, rolArea, mantenimiento);
    }

    private void crearUsuario(String usuario, String nombre, String claveHash, Rol rol, Area area) {
        Usuario u = new Usuario();
        u.setUsuario(usuario);
        u.setNombre(nombre);
        u.setClaveHash(claveHash);
        u.setRol(rol);
        u.setArea(area);
        u.setActivo(true);
        usuarioRepository.save(u);
    }
}
