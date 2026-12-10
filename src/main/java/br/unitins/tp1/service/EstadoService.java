package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EstadoDTO;
import br.unitins.tp1.dto.EstadoResponseDTO;

public interface EstadoService {
    EstadoResponseDTO create(EstadoDTO dto);
    EstadoResponseDTO update(Long id, EstadoDTO dto);
    List<EstadoResponseDTO> findAll();
    EstadoResponseDTO findById(Long id);
    void delete(Long id);
}
