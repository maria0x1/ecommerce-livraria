package br.unitins.tp1.model;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
@Entity @Table(name="reserva_estoque")
public class ReservaEstoque extends DefaultEntity {
 @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="id_pedido",nullable=false,unique=true) private Pedido pedido;
 @Column(name="data_reserva",nullable=false) private LocalDateTime dataReserva;
 @Column(name="data_expiracao",nullable=false) private LocalDateTime dataExpiracao;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=16) private StatusReserva status;
 @OneToMany(mappedBy="reserva",cascade=CascadeType.ALL,orphanRemoval=true) private List<ItemReservaEstoque> itens=new ArrayList<>();
 public Pedido getPedido(){return pedido;} public void setPedido(Pedido v){pedido=v;} public LocalDateTime getDataReserva(){return dataReserva;} public void setDataReserva(LocalDateTime v){dataReserva=v;} public LocalDateTime getDataExpiracao(){return dataExpiracao;} public void setDataExpiracao(LocalDateTime v){dataExpiracao=v;} public StatusReserva getStatus(){return status;} public void setStatus(StatusReserva v){status=v;} public List<ItemReservaEstoque> getItens(){return itens;} public void adicionarItem(ItemReservaEstoque i){itens.add(i);i.setReserva(this);}
 public boolean expiradaEm(LocalDateTime agora){return !dataExpiracao.isAfter(agora);}
}
