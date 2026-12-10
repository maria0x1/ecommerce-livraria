package br.unitins.tp1.dto;

import br.unitins.tp1.model.Cidade;

public record CidadeResponseDTO(Long id, String nome, Long idEstado, String estado, String siglaEstado) {
    public static CidadeResponseDTO valueOf(Cidade cidade) {
        return new CidadeResponseDTO(
                cidade.getId(), cidade.getNome(), cidade.getEstado().getId(),
                cidade.getEstado().getNome(), cidade.getEstado().getSigla());
    }
}
