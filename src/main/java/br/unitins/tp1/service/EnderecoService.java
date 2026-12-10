package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;

/** Owner identity is internal and must be supplied by the authenticated-subject service. */
public interface EnderecoService {
    EnderecoResponseDTO create(String keycloakId, EnderecoDTO dto);
    EnderecoResponseDTO updateDoTitular(String keycloakId, Long enderecoId, EnderecoDTO dto);
    List<EnderecoResponseDTO> listarDoTitular(String keycloakId);
    EnderecoResponseDTO buscarDoTitular(String keycloakId, Long enderecoId);
    void excluirDoTitular(String keycloakId, Long enderecoId);
}
