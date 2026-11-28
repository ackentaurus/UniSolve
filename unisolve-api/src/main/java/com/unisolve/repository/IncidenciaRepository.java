package com.unisolve.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.unisolve.entity.Incidencia;

public interface IncidenciaRepository extends JpaRepository<Incidencia, Integer> {
}
