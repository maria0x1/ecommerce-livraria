package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;

/** Owner identity is internal and must be supplied by the authenticated-subject service. */
public interface EnderecoService {
    EnderecoResponseDTO create(String usuarioId, EnderecoDTO dto);
    EnderecoResponseDTO updateDoTitular(String usuarioId, Long enderecoId, EnderecoDTO dto);
    List<EnderecoResponseDTO> listarDoTitular(String usuarioId);
    EnderecoResponseDTO buscarDoTitular(String usuarioId, Long enderecoId);
    void excluirDoTitular(String usuarioId, Long enderecoId);
}
