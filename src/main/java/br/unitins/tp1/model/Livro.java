package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Livro extends DefaultEntity {
    
    @NotBlank
    private String titulo;

    @NotBlank
    private String autor;

    @Column(length = 32, unique = true)
    private String isbn;

    @Column(nullable = false, precision = 12, scale = 2)
    @PositiveOrZero
    private BigDecimal preco;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_catalogo", nullable = false, length = 16)
    private StatusCatalogo statusCatalogo = StatusCatalogo.RASCUNHO;

    @OneToMany(mappedBy = "livro", cascade = jakarta.persistence.CascadeType.PERSIST)
    private List<HistoricoPrecoLivro> historicoPrecos = new ArrayList<>();

    @Column(name = "data_publicacao")
    private LocalDate dataPublicacao;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_editora", nullable = false)
    private Editora editora;

    @ManyToMany
    @JoinTable(name = "livro_categoria",
            joinColumns = @JoinColumn(name = "id_livro"),
            inverseJoinColumns = @JoinColumn(name = "id_categoria"))
    private List<Categoria> categorias = new ArrayList<>();
    
    public String getTitulo() {
        return titulo;
    }
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
    public String getAutor() {
        return autor;
    }
    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void alterarPrecoComHistorico(HistoricoPrecoLivro historico) {
        if (historico == null || historico.getLivro() != this || historico.getPrecoNovo() == null
                || historico.getPrecoNovo().signum() < 0) {
            throw new IllegalArgumentException("O histórico de preço informado é inválido.");
        }
        BigDecimal precoAnteriorHistorico = historico.getPrecoAnterior();
        if (preco == null ? precoAnteriorHistorico != null
                : precoAnteriorHistorico == null || preco.compareTo(precoAnteriorHistorico) != 0) {
            throw new IllegalArgumentException("O histórico não corresponde ao preço atual do livro.");
        }
        this.preco = historico.getPrecoNovo().setScale(2, RoundingMode.HALF_UP);
        historicoPrecos.add(historico);
    }

    public StatusCatalogo getStatusCatalogo() {
        return statusCatalogo;
    }

    public void setStatusCatalogo(StatusCatalogo statusCatalogo) {
        this.statusCatalogo = statusCatalogo;
    }

    public void publicar() {
        statusCatalogo = StatusCatalogo.PUBLICADO;
    }

    public void inativar() {
        statusCatalogo = StatusCatalogo.INATIVO;
    }

    public boolean podeSerAdicionadoACompra() {
        return statusCatalogo == StatusCatalogo.PUBLICADO;
    }

    public List<HistoricoPrecoLivro> getHistoricoPrecos() {
        return historicoPrecos;
    }

    public LocalDate getDataPublicacao() {
        return dataPublicacao;
    }

    public void setDataPublicacao(LocalDate dataPublicacao) {
        this.dataPublicacao = dataPublicacao;
    }

    public Editora getEditora() {
        return editora;
    }
    public void setEditora(Editora editora) {
        this.editora = editora;
    }

    public List<Categoria> getCategorias() {
        return categorias;
    }

    public void setCategorias(List<Categoria> categorias) {
        this.categorias = categorias;
    }

    public BigDecimal aplicarDesconto(BigDecimal percentual) {
        if (percentual == null || percentual.compareTo(BigDecimal.ZERO) < 0
                || percentual.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("O percentual de desconto deve estar entre 0 e 100.");
        }
        if (preco == null || preco.signum() < 0) {
            throw new IllegalStateException("O livro deve ter um preço válido para aplicar desconto.");
        }

        BigDecimal fator = BigDecimal.ONE.subtract(percentual.movePointLeft(2));
        return preco.multiply(fator)
                .setScale(2, RoundingMode.HALF_UP)
                .max(BigDecimal.ZERO);
    }
}
