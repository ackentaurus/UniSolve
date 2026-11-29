package com.unisolve.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.unisolve.entity.Incidencia;

public interface IncidenciaRepository extends JpaRepository<Incidencia, Integer> {

    @EntityGraph(attributePaths = {"usuario", "usuario.rol", "categoria", "estado", "area"})
    List<Incidencia> findAllByOrderByFechaRegistroDescIdIncidenciaDesc();

    @EntityGraph(attributePaths = {"usuario", "usuario.rol", "categoria", "estado", "area"})
    Optional<Incidencia> findWithDetalleByIdIncidencia(Integer idIncidencia);
}
