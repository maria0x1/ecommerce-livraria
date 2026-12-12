package br.unitins.tp1.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;
@Entity @Table(name="pagamento")
public class Pagamento extends DefaultEntity {
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_pedido",nullable=false,unique=true) private Pedido pedido;
 @Column(name="data_criacao",nullable=false) private LocalDateTime dataCriacao;
 @Column(name="data_processamento") private LocalDateTime dataProcessamento;
 @Column(nullable=false,precision=12,scale=2) private BigDecimal valor;
 @Enumerated(EnumType.STRING) @Column(name="forma_pagamento",nullable=false,length=16) private FormaPagamento formaPagamento;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) private StatusPagamento status;
 public Pedido getPedido(){return pedido;} public void setPedido(Pedido v){pedido=v;} public LocalDateTime getDataCriacao(){return dataCriacao;} public void setDataCriacao(LocalDateTime v){dataCriacao=v;} public LocalDateTime getDataProcessamento(){return dataProcessamento;} public void setDataProcessamento(LocalDateTime v){dataProcessamento=v;} public BigDecimal getValor(){return valor;} public void setValor(BigDecimal v){valor=v;} public FormaPagamento getFormaPagamento(){return formaPagamento;} public void setFormaPagamento(FormaPagamento v){formaPagamento=v;} public StatusPagamento getStatus(){return status;} public void setStatus(StatusPagamento v){status=v;}
}
