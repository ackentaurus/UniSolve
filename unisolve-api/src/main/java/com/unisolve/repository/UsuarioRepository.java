package com.unisolve.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.unisolve.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    @EntityGraph(attributePaths = {"rol", "area"})
    Optional<Usuario> findByUsuario(String usuario);

    boolean existsByUsuario(String usuario);

    @EntityGraph(attributePaths = {"rol", "area"})
    List<Usuario> findAllByOrderByIdUsuarioAsc();
}
