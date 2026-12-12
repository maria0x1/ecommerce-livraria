package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import br.unitins.tp1.dto.*;
import br.unitins.tp1.model.*;

class LivroCatalogoDtoTest {
    @Test void resumoFisicoExponeEstoqueComoDisponibilidade() {
        LivroFisico livro = livroFisico(8);
        LivroResumoResponseDTO dto = LivroResumoResponseDTO.fromEntity(livro);
        assertEquals(9L, dto.id()); assertEquals(TipoLivro.FISICO, dto.tipo());
        assertEquals(8, dto.disponibilidade()); assertEquals(new BigDecimal("42.90"), dto.preco());
    }

    @Test void detalheFisicoIncluiEditoraCategoriasEEspecificidades() {
        LivroFisico livro = livroFisico(4);
        LivroDetalheResponseDTO dto = LivroDetalheResponseDTO.fromEntity(livro);
        assertEquals("Editora teste", dto.editora()); assertEquals(java.util.List.of("Romance"), dto.categorias());
        assertEquals(0.5, dto.pesoKg()); assertEquals("Brochura", dto.tipoCapa());
        assertNull(dto.formatoArquivo()); assertEquals(LocalDate.of(2020, 1, 2), dto.dataPublicacao());
    }

    @Test void resumoEDetalheDigitalPublicadoIndicamDisponibilidadeDeCompra() {
        LivroDigital livro = base(new LivroDigital()); livro.setFormatoArquivo("EPUB"); livro.setTamanhoMb(2.0);
        livro.setLicencaDrm("DRM"); livro.publicar();
        assertEquals(1, LivroResumoResponseDTO.fromEntity(livro).disponibilidade());
        LivroDetalheResponseDTO dto=LivroDetalheResponseDTO.fromEntity(livro);
        assertEquals(TipoLivro.DIGITAL,dto.tipo()); assertEquals("EPUB",dto.formatoArquivo()); assertNull(dto.pesoKg());
    }

    @Test void digitalNaoPublicadoNaoFicaDisponivel() {
        LivroDigital livro=base(new LivroDigital());
        assertEquals(0,LivroResumoResponseDTO.fromEntity(livro).disponibilidade());
    }

    private LivroFisico livroFisico(int stock) {
        LivroFisico livro=base(new LivroFisico()); livro.setPesoKg(.5); livro.setTipoCapa("Brochura"); livro.setQuantidadeEstoque(stock); livro.publicar(); return livro;
    }
    private <T extends Livro> T base(T livro) {
        livro.setId(9L); livro.setTitulo("Livro teste"); livro.setAutor("Autor teste"); livro.alterarPrecoComHistorico(new HistoricoPrecoLivro(livro, null, new BigDecimal("42.90"), java.time.LocalDateTime.now())); livro.setIsbn("isbn"); livro.setDataPublicacao(LocalDate.of(2020,1,2));
        Editora editora=new Editora(); editora.setNome("Editora teste"); livro.setEditora(editora);
        Categoria categoria=new Categoria(); categoria.setNome("Romance"); livro.setCategorias(new ArrayList<>(java.util.List.of(categoria)));
        return livro;
    }
}
