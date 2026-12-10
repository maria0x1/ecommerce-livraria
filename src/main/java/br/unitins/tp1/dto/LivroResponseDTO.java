package br.unitins.tp1.dto;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

import br.unitins.tp1.model.Livro;
import br.unitins.tp1.model.StatusCatalogo;

public record LivroResponseDTO(
    String titulo,
    String autor,
    String isbn,
    BigDecimal preco,
    LocalDate dataPublicacao,
    Long idEditora,
    List<CategoriaResponseDTO> categorias,
    StatusCatalogo statusCatalogo
) {
    public static LivroResponseDTO fromEntity(Livro livro) {
        return new LivroResponseDTO(
            livro.getTitulo(),
            livro.getAutor(),
            livro.getIsbn(),
            livro.getPreco(),
            livro.getDataPublicacao(),
            livro.getEditora().getId(),
            livro.getCategorias().stream().map(CategoriaResponseDTO::valueOf).toList(),
            livro.getStatusCatalogo()
        );
    }
}
