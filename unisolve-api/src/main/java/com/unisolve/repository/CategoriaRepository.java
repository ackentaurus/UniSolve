package com.unisolve.repository;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.unisolve.entity.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
    @EntityGraph(attributePaths = {"areaSugerida"})
    List<Categoria> findAllByOrderByIdCategoriaAsc();
}
