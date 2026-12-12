package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;

@Entity @Table(name="pedido")
public class Pedido extends DefaultEntity {
 @Column(nullable=false,unique=true,length=64) private String numero;
 @Column(name="data_pedido",nullable=false) private LocalDateTime dataPedido;
 @Column(name="valor_total",nullable=false,precision=12,scale=2) private BigDecimal valorTotal;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=32) private StatusPedido status;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_cliente",nullable=false,updatable=false) private Cliente cliente;
 @Embedded private EnderecoEntregaSnapshot enderecoEntrega;
 @OneToMany(mappedBy="pedido",cascade=CascadeType.ALL,orphanRemoval=true) private List<ItemPedido> itens=new ArrayList<>();
 public String getNumero(){return numero;} public void setNumero(String v){numero=v;} public LocalDateTime getDataPedido(){return dataPedido;} public void setDataPedido(LocalDateTime v){dataPedido=v;}
 public BigDecimal getValorTotal(){return valorTotal;} public void setValorTotal(BigDecimal v){valorTotal=v;} public StatusPedido getStatus(){return status;} public void setStatus(StatusPedido v){status=v;}
 public Cliente getCliente(){return cliente;} public void setCliente(Cliente v){cliente=v;} public EnderecoEntregaSnapshot getEnderecoEntrega(){return enderecoEntrega;} public void setEnderecoEntrega(EnderecoEntregaSnapshot v){enderecoEntrega=v;}
 public List<ItemPedido> getItens(){return itens;} public void adicionarItem(ItemPedido i){itens.add(i);i.setPedido(this);}
 public void transicionarPara(StatusPedido destino){boolean permitido=switch(status){case ABERTO->destino==StatusPedido.AGUARDANDO_PAGAMENTO||destino==StatusPedido.CANCELADO||destino==StatusPedido.EXPIRADO;case AGUARDANDO_PAGAMENTO->destino==StatusPedido.PAGO||destino==StatusPedido.PAGAMENTO_RECUSADO||destino==StatusPedido.CANCELADO||destino==StatusPedido.EXPIRADO;default->false;};if(!permitido)throw new IllegalStateException("Transição de status de pedido inválida.");status=destino;}
}
