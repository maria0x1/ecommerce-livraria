package br.unitins.tp1.dto;

import br.unitins.tp1.model.Cliente;

public record ClienteResponseDTO(Long id, String nome, String cpf, String telefone, boolean ativo) {
    public static ClienteResponseDTO valueOf(Cliente cliente) {
        return new ClienteResponseDTO(
                cliente.getId(), cliente.getNome(), cliente.getCpf(), cliente.getTelefone(), cliente.isAtivo());
    }
}
