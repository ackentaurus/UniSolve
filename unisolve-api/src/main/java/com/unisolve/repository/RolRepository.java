package com.unisolve.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.unisolve.entity.Rol;

public interface RolRepository extends JpaRepository<Rol, Integer> {
    Optional<Rol> findByCodigo(String codigo);
}
