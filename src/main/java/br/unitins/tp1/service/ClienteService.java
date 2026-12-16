package br.unitins.tp1.service;

import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.dto.ClienteResponseDTO;

/** As operações de titular recebem o ID local do usuário autenticado. */
public interface ClienteService {
    ClienteResponseDTO create(String usuarioId, ClienteDTO dto);
    ResultadoCriacaoCliente createComResultado(String usuarioId, ClienteDTO dto);
    ClienteResponseDTO createBasico(String usuarioId, String nome);
    ClienteResponseDTO atualizarDoTitular(String usuarioId, ClienteDTO dto);
    ClienteResponseDTO buscarDoTitular(String usuarioId);
    void desativarDoTitular(String usuarioId);
}
