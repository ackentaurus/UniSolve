package com.unisolve.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.unisolve.entity.Estado;

public interface EstadoRepository extends JpaRepository<Estado, Integer> {
    Optional<Estado> findByCodigo(String codigo);
    List<Estado> findAllByOrderByOrdenAsc();
}
