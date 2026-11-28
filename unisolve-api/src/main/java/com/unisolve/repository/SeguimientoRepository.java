package com.unisolve.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.unisolve.entity.Seguimiento;

public interface SeguimientoRepository extends JpaRepository<Seguimiento, Integer> {
    @EntityGraph(attributePaths = {"usuario", "estadoAnterior", "estadoNuevo"})
    List<Seguimiento> findByIncidenciaIdIncidenciaOrderByFechaAscIdSeguimientoAsc(Integer idIncidencia);
}
