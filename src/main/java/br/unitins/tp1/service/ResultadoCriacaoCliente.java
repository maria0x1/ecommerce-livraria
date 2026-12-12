package br.unitins.tp1.service;

import br.unitins.tp1.dto.ClienteResponseDTO;

public record ResultadoCriacaoCliente(ClienteResponseDTO cliente, boolean criado) {
}
