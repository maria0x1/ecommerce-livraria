package br.unitins.tp1.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "livro_fisico")
public class LivroFisico extends Livro {
    @Positive
    @Column(name = "peso_kg")
    private Double pesoKg;

    @jakarta.persistence.Column(name = "quantidade_estoque", nullable=false)
    @PositiveOrZero
    private Integer quantidadeEstoque;

    @jakarta.persistence.Column(name="quantidade_reservada", nullable=false)
    @PositiveOrZero
    private Integer quantidadeReservada = 0;

    @NotBlank
    @Column(name = "tipo_capa", length = 80)
    private String tipoCapa;
    
    public Double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(Double pesoKg) {
        this.pesoKg = pesoKg;
    }

    public Integer getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
        if (quantidadeEstoque == null || quantidadeEstoque < getQuantidadeReservada()) throw new IllegalArgumentException("Estoque inválido.");
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public Integer getQuantidadeReservada() { return quantidadeReservada == null ? 0 : quantidadeReservada; }
    public int getQuantidadeDisponivel() { return Math.max(0, (quantidadeEstoque == null ? 0 : quantidadeEstoque) - getQuantidadeReservada()); }
    public void reservar(int quantidade) {
        if (quantidade <= 0 || quantidade > getQuantidadeDisponivel()) throw new IllegalStateException("Estoque insuficiente.");
        quantidadeReservada=getQuantidadeReservada()+quantidade;
    }
    public void liberarReserva(int quantidade) {
        if (quantidade <= 0 || quantidade > getQuantidadeReservada()) throw new IllegalStateException("Reserva de estoque inválida.");
        quantidadeReservada=getQuantidadeReservada()-quantidade;
    }
    public void consumirReserva(int quantidade) {
        if (quantidade <= 0 || quantidade > getQuantidadeReservada() || quantidade > (quantidadeEstoque == null ? 0 : quantidadeEstoque)) throw new IllegalStateException("Reserva de estoque inválida.");
        quantidadeEstoque-=quantidade; quantidadeReservada=getQuantidadeReservada()-quantidade;
    }

    public String getTipoCapa() {
        return tipoCapa;
    }

    public void setTipoCapa(String tipoCapa) {
        this.tipoCapa = tipoCapa;
    }

    public void baixarEstoque(Integer quantidade) {
        if (quantidade == null || quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade a baixar deve ser positiva.");
        }
        if (getQuantidadeDisponivel() < quantidade) {
            throw new IllegalStateException("Estoque insuficiente.");
        }
        quantidadeEstoque -= quantidade;
    }
}
