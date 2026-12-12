package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import br.unitins.tp1.model.Livro;
import br.unitins.tp1.model.LivroDigital;
import br.unitins.tp1.model.LivroFisico;

public record LivroDetalheResponseDTO(Long id, String titulo, String autor, BigDecimal preco,
        String isbn, TipoLivro tipo, int disponibilidade, String editora, List<String> categorias,
        LocalDate dataPublicacao, Double pesoKg, String tipoCapa, String formatoArquivo,
        Double tamanhoMb, String licencaDrm) {
    public static LivroDetalheResponseDTO fromEntity(Livro livro) {
        LivroResumoResponseDTO resumo = LivroResumoResponseDTO.fromEntity(livro);
        LivroFisico fisico = livro instanceof LivroFisico f ? f : null;
        LivroDigital digital = livro instanceof LivroDigital d ? d : null;
        return new LivroDetalheResponseDTO(resumo.id(), resumo.titulo(), resumo.autor(), resumo.preco(),
                resumo.isbn(), resumo.tipo(), resumo.disponibilidade(), livro.getEditora().getNome(),
                livro.getCategorias().stream().map(c -> c.getNome()).toList(), livro.getDataPublicacao(),
                fisico == null ? null : fisico.getPesoKg(), fisico == null ? null : fisico.getTipoCapa(),
                digital == null ? null : digital.getFormatoArquivo(), digital == null ? null : digital.getTamanhoMb(),
                digital == null ? null : digital.getLicencaDrm());
    }
}
