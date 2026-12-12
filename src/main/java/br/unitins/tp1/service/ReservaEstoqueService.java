package br.unitins.tp1.service;
import java.time.LocalDateTime;
import java.util.*;
import br.unitins.tp1.model.*;
import br.unitins.tp1.repository.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped public class ReservaEstoqueService {
 @Inject ReservaEstoqueRepository reservas;
 @Inject LivroFisicoRepository livrosFisicos;
 @Inject PedidoRepository pedidos;
 @Inject PagamentoRepository pagamentos;
 @Inject @org.eclipse.microprofile.config.inject.ConfigProperty(name="ecommerce.reserva.tempo-minutos", defaultValue="15") int minutosReserva;

 @Transactional public ReservaEstoque criar(Pedido pedido,Map<LivroFisico,Integer> quantidades){
  if(quantidades.isEmpty())return null;
  if(minutosReserva<=0)throw new IllegalStateException("O prazo de reserva deve ser positivo.");
  LocalDateTime agora=LocalDateTime.now();ReservaEstoque r=new ReservaEstoque();r.setPedido(pedido);r.setDataReserva(agora);r.setDataExpiracao(agora.plusMinutes(minutosReserva));r.setStatus(StatusReserva.ATIVA);
  quantidades.entrySet().stream().sorted(Comparator.comparing(e->e.getKey().getId())).forEach(e->{LivroFisico fisico=livrosFisicos.findById(e.getKey().getId(),jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);if(fisico==null)throw new jakarta.ws.rs.NotFoundException("Livro físico não encontrado.");fisico.reservar(e.getValue());ItemReservaEstoque i=new ItemReservaEstoque();i.setLivro(fisico);i.setQuantidade(e.getValue());r.adicionarItem(i);});
  reservas.persist(r);return r;
 }
 @Transactional public boolean liberar(ReservaEstoque r,StatusReserva destino){
  if(r==null||r.getStatus()!=StatusReserva.ATIVA)return false;
  for(ItemReservaEstoque i:r.getItens().stream().sorted(Comparator.comparing(x->x.getLivro().getId())).toList()){
   LivroFisico f=livrosFisicos.findById(i.getLivro().getId(),jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
   if(f==null)throw new IllegalStateException("Item reservado sem produto físico.");
   if(destino==StatusReserva.CONSUMIDA)f.consumirReserva(i.getQuantidade());else f.liberarReserva(i.getQuantidade());
  }
  r.setStatus(destino);return true;
 }
 @Transactional public int expirarVencidas(){int total=0;LocalDateTime agora=LocalDateTime.now();
  for(Long reservaId:reservas.findExpiredIds(agora)){
   ReservaEstoque initial=reservas.findById(reservaId);if(initial==null)continue;
   Pedido p=pedidos.findForUpdate(initial.getPedido().getId());if(p==null)continue;
   ReservaEstoque r=reservas.findByPedidoForUpdate(p.getId());
   if(r==null||r.getStatus()!=StatusReserva.ATIVA||!r.expiradaEm(agora))continue;
   if(liberar(r,StatusReserva.EXPIRADA)){if(p.getStatus()==StatusPedido.AGUARDANDO_PAGAMENTO)p.transicionarPara(StatusPedido.EXPIRADO);Pagamento pg=pagamentos.findByPedidoForUpdate(p.getId());if(pg!=null&&pg.getStatus()==StatusPagamento.PENDENTE){pg.setStatus(StatusPagamento.RECUSADO);pg.setDataProcessamento(agora);}total++;}
  }return total;
 }
}
