package br.unitins.tp1.service;

import java.util.List;
import java.math.BigDecimal;

import br.unitins.tp1.dto.LivroDigitalDTO;
import br.unitins.tp1.dto.LivroDigitalResponseDTO;
import jakarta.validation.Valid;

public interface LivroDigitalService {
    LivroDigitalResponseDTO create(@Valid LivroDigitalDTO dto);
    LivroDigitalResponseDTO update(Long id, @Valid LivroDigitalDTO dto);
    List<LivroDigitalResponseDTO> findAll();
    LivroDigitalResponseDTO findById(Long id);
    LivroDigitalResponseDTO aplicarDesconto(Long id, BigDecimal percentual);
    LivroDigitalResponseDTO publicar(Long id);
    LivroDigitalResponseDTO inativar(Long id);
    void delete(Long id);
}
