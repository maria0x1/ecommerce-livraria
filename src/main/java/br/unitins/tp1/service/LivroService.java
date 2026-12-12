package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.LivroDetalheResponseDTO;
import br.unitins.tp1.dto.LivroResumoResponseDTO;

public interface LivroService {
    LivroDetalheResponseDTO findByID(Long id);
    List<LivroResumoResponseDTO> findAll();
    List<LivroResumoResponseDTO> findByTitulo(String titulo);
    List<LivroResumoResponseDTO> findByAutor(String autor);
    List<LivroResumoResponseDTO> findByEditora(String editora);
}
