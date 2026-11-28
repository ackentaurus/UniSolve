package com.unisolve.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.unisolve.entity.Solucion;

public interface SolucionRepository extends JpaRepository<Solucion, Integer> {
    Optional<Solucion> findByIncidenciaIdIncidenciaAndVigenteTrue(Integer idIncidencia);
}
