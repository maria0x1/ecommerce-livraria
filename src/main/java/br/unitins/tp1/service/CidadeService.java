package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.CidadeDTO;
import br.unitins.tp1.dto.CidadeResponseDTO;

public interface CidadeService {
    CidadeResponseDTO create(CidadeDTO dto);
    CidadeResponseDTO update(Long id, CidadeDTO dto);
    List<CidadeResponseDTO> findAll();
    CidadeResponseDTO findById(Long id);
    void delete(Long id);
}
