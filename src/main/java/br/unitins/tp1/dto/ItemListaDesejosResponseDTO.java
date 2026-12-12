package br.unitins.tp1.dto;

import java.time.LocalDateTime;
import br.unitins.tp1.model.ItemListaDesejos;

public record ItemListaDesejosResponseDTO(Long livroId, String titulo, String autor, java.math.BigDecimal preco,
        String isbn, TipoLivro tipo, int disponibilidade, LocalDateTime dataAdicao) {
    public static ItemListaDesejosResponseDTO fromEntity(ItemListaDesejos item) {
        LivroResumoResponseDTO l=LivroResumoResponseDTO.fromEntity(item.getLivro());
        return new ItemListaDesejosResponseDTO(l.id(),l.titulo(),l.autor(),l.preco(),l.isbn(),l.tipo(),l.disponibilidade(),item.getDataAdicao());
    }
}
