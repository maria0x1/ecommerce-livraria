package br.unitins.tp1.service;

import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.dto.ClienteResponseDTO;

/** Domain operations; keycloakId must come from a trusted authentication layer. */
public interface ClienteService {
    ClienteResponseDTO create(String keycloakId, ClienteDTO dto);
    ResultadoCriacaoCliente createComResultado(String keycloakId, ClienteDTO dto);
    ClienteResponseDTO createBasico(String keycloakId, String nome);
    ClienteResponseDTO atualizarDoTitular(String keycloakId, ClienteDTO dto);
    ClienteResponseDTO buscarDoTitular(String keycloakId);
    void desativarDoTitular(String keycloakId);
}
