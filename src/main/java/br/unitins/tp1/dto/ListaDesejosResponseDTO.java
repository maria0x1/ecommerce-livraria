package br.unitins.tp1.dto;

import java.time.LocalDateTime;
import java.util.List;
import br.unitins.tp1.model.ListaDesejos;

public record ListaDesejosResponseDTO(Long id, LocalDateTime dataCriacao, List<ItemListaDesejosResponseDTO> itens) {
    public static ListaDesejosResponseDTO fromEntity(ListaDesejos lista) {
        return new ListaDesejosResponseDTO(lista.getId(),lista.getDataCriacao(),lista.getItens().stream().map(ItemListaDesejosResponseDTO::fromEntity).toList());
    }
}
