package com.unisolve.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.unisolve.dto.AreaResponse;
import com.unisolve.dto.CategoriaResponse;
import com.unisolve.dto.EstadoResponse;
import com.unisolve.dto.RolResponse;
import com.unisolve.repository.AreaRepository;
import com.unisolve.repository.CategoriaRepository;
import com.unisolve.repository.EstadoRepository;
import com.unisolve.repository.RolRepository;

@Service
public class CatalogoService {

    private final RolRepository rolRepository;
    private final AreaRepository areaRepository;
    private final EstadoRepository estadoRepository;
    private final CategoriaRepository categoriaRepository;

    public CatalogoService(
            RolRepository rolRepository,
            AreaRepository areaRepository,
            EstadoRepository estadoRepository,
            CategoriaRepository categoriaRepository
    ) {
        this.rolRepository = rolRepository;
        this.areaRepository = areaRepository;
        this.estadoRepository = estadoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<RolResponse> listarRoles() {
        return rolRepository.findAll()
                .stream()
                .map(RolResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AreaResponse> listarAreasActivas() {
        return areaRepository.findByActivaTrueOrderByNombreAsc()
                .stream()
                .map(AreaResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EstadoResponse> listarEstados() {
        return estadoRepository.findAllByOrderByOrdenAsc()
                .stream()
                .map(EstadoResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarCategorias() {
        return categoriaRepository.findAllByOrderByIdCategoriaAsc()
                .stream()
                .map(CategoriaResponse::fromEntity)
                .toList();
    }
}
