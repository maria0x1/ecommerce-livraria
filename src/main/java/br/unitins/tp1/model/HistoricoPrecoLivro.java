package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "historico_preco_livro", indexes = @Index(name = "idx_historico_preco_livro_data", columnList = "id_livro, data_alteracao"))
public class HistoricoPrecoLivro extends DefaultEntity {

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_livro", nullable = false)
    private Livro livro;

    @Column(name = "preco_anterior", precision = 12, scale = 2)
    private BigDecimal precoAnterior;

    @NotNull
    @PositiveOrZero
    @Column(name = "preco_novo", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoNovo;

    @NotNull
    @Column(name = "data_alteracao", nullable = false)
    private LocalDateTime dataAlteracao;

    protected HistoricoPrecoLivro() {
    }

    public HistoricoPrecoLivro(Livro livro, BigDecimal precoAnterior, BigDecimal precoNovo, LocalDateTime dataAlteracao) {
        this.livro = livro;
        this.precoAnterior = precoAnterior;
        this.precoNovo = precoNovo;
        this.dataAlteracao = dataAlteracao;
    }

    public Livro getLivro() { return livro; }
    public BigDecimal getPrecoAnterior() { return precoAnterior; }
    public BigDecimal getPrecoNovo() { return precoNovo; }
    public LocalDateTime getDataAlteracao() { return dataAlteracao; }
}
