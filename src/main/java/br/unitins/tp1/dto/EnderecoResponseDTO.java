package br.unitins.tp1.dto;

import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.TipoEndereco;

public record EnderecoResponseDTO(
        Long id,
        String cep,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        TipoEndereco tipo,
        Long idCidade,
        String cidade,
        String estado,
        String siglaEstado) {

    public static EnderecoResponseDTO valueOf(Endereco endereco) {
        return new EnderecoResponseDTO(
                endereco.getId(), endereco.getCep(), endereco.getLogradouro(), endereco.getNumero(),
                endereco.getComplemento(), endereco.getBairro(), endereco.getTipo(),
                endereco.getCidade().getId(), endereco.getCidade().getNome(),
                endereco.getCidade().getEstado().getNome(), endereco.getCidade().getEstado().getSigla());
    }
}
