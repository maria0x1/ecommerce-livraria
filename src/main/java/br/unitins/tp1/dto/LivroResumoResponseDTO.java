package br.unitins.tp1.dto;

import java.math.BigDecimal;
import br.unitins.tp1.model.Livro;
import br.unitins.tp1.model.LivroDigital;
import br.unitins.tp1.model.LivroFisico;

public record LivroResumoResponseDTO(Long id, String titulo, String autor, BigDecimal preco,
        String isbn, TipoLivro tipo, int disponibilidade) {
    public static LivroResumoResponseDTO fromEntity(Livro livro) {
        TipoLivro tipo = livro instanceof LivroFisico ? TipoLivro.FISICO : TipoLivro.DIGITAL;
        int disponibilidade = livro instanceof LivroFisico fisico
                ? fisico.getQuantidadeDisponivel()
                : (livro instanceof LivroDigital && livro.podeSerAdicionadoACompra() ? 1 : 0);
        return new LivroResumoResponseDTO(livro.getId(), livro.getTitulo(), livro.getAutor(),
                livro.getPreco(), livro.getIsbn(), tipo, disponibilidade);
    }
}
