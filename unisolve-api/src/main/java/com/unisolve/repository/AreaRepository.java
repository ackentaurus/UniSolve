package com.unisolve.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.unisolve.entity.Area;

public interface AreaRepository extends JpaRepository<Area, Integer> {
    Optional<Area> findByNombre(String nombre);
    List<Area> findByActivaTrueOrderByNombreAsc();
}
