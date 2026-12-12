package br.unitins.tp1.service;
import java.time.LocalDateTime;
import br.unitins.tp1.dto.PagamentoResponseDTO;
import br.unitins.tp1.model.*;
import br.unitins.tp1.repository.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;

@ApplicationScoped public class PagamentoServiceImpl implements PagamentoService {
 @Inject UsuarioAutenticadoService usuario;@Inject PedidoRepository pedidos;@Inject PagamentoRepository pagamentos;@Inject ReservaEstoqueRepository reservas;@Inject ReservaEstoqueService reservaService;
 @Override @Transactional public PagamentoResponseDTO processar(Long pedidoId,boolean aprovado){
  Cliente c=usuario.getClienteAutenticado();Pedido p=pedidos.findOwnedForUpdate(pedidoId,c.getId());if(p==null)throw new NotFoundException("Pedido não encontrado.");
  Pagamento pg=pagamentos.findByPedidoForUpdate(p.getId());if(pg==null)throw new NotFoundException("Pagamento não encontrado.");
  if(pg.getStatus()!=StatusPagamento.PENDENTE){if((aprovado&&pg.getStatus()==StatusPagamento.APROVADO)||(!aprovado&&pg.getStatus()==StatusPagamento.RECUSADO))return response(p,pg);throw new WebApplicationException("Pagamento já processado.",409);}
  ReservaEstoque r=reservas.findByPedidoForUpdate(p.getId());LocalDateTime agora=LocalDateTime.now();
  if(r!=null&&r.getStatus()==StatusReserva.ATIVA&&r.expiradaEm(agora)){
   reservaService.liberar(r,StatusReserva.EXPIRADA);r.setStatus(StatusReserva.EXPIRADA);p.transicionarPara(StatusPedido.EXPIRADO);pg.setStatus(StatusPagamento.RECUSADO);pg.setDataProcessamento(agora);return response(p,pg);
  }
  if(aprovado){if(temItemFisico(p)&&r==null)throw new WebApplicationException("Reserva não está ativa.",409);if(r!=null&&r.getStatus()!=StatusReserva.ATIVA)throw new WebApplicationException("Reserva não está ativa.",409);if(r!=null)reservaService.liberar(r,StatusReserva.CONSUMIDA);p.transicionarPara(StatusPedido.PAGO);pg.setStatus(StatusPagamento.APROVADO);}
  else {if(r!=null&&r.getStatus()==StatusReserva.ATIVA)reservaService.liberar(r,StatusReserva.LIBERADA);p.transicionarPara(StatusPedido.PAGAMENTO_RECUSADO);pg.setStatus(StatusPagamento.RECUSADO);}
  pg.setDataProcessamento(agora);return response(p,pg);
 }
 private PagamentoResponseDTO response(Pedido p,Pagamento pg){return new PagamentoResponseDTO(p.getId(),p.getStatus(),pg.getStatus(),pg.getValor(),pg.getFormaPagamento(),pg.getDataProcessamento());}
 private boolean temItemFisico(Pedido pedido){return pedido.getItens().stream().anyMatch(item->item.getLivro() instanceof LivroFisico);}
}
