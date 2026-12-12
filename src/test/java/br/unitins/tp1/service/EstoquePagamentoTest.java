package br.unitins.tp1.service;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import br.unitins.tp1.dto.PagamentoResponseDTO;
import br.unitins.tp1.model.*;
import br.unitins.tp1.repository.*;
import jakarta.ws.rs.WebApplicationException;

class EstoquePagamentoTest {
 @Test void estoqueDisponivelReservaConsumoELiberacaoMantemSaldo(){LivroFisico b=new LivroFisico();b.setQuantidadeEstoque(5);assertEquals(5,b.getQuantidadeDisponivel());b.reservar(3);assertEquals(2,b.getQuantidadeDisponivel());b.liberarReserva(1);assertEquals(3,b.getQuantidadeDisponivel());b.consumirReserva(2);assertEquals(3,b.getQuantidadeEstoque());assertEquals(0,b.getQuantidadeReservada());}
 @Test void estoqueRejeitaReservaNegativaOuAcimaDaDisponibilidade(){LivroFisico b=new LivroFisico();b.setQuantidadeEstoque(2);assertThrows(IllegalStateException.class,()->b.reservar(3));assertThrows(IllegalStateException.class,()->b.reservar(0));assertThrows(IllegalArgumentException.class,()->b.setQuantidadeEstoque(-1));}

 UsuarioAutenticadoService usuario;PedidoRepository pedidos;PagamentoRepository pagamentos;ReservaEstoqueRepository reservas;ReservaEstoqueService reservaService;PagamentoServiceImpl service;Cliente cliente;
 @BeforeEach void setup(){usuario=mock(UsuarioAutenticadoService.class);pedidos=mock(PedidoRepository.class);pagamentos=mock(PagamentoRepository.class);reservas=mock(ReservaEstoqueRepository.class);reservaService=mock(ReservaEstoqueService.class);service=new PagamentoServiceImpl();service.usuario=usuario;service.pedidos=pedidos;service.pagamentos=pagamentos;service.reservas=reservas;service.reservaService=reservaService;cliente=new Cliente();cliente.setId(2L);when(usuario.getClienteAutenticado()).thenReturn(cliente);}
 @Test void approvalConsumesReservationAndIsIdempotent(){Pedido p=pedido(9L);Pagamento pg=payment(p);ReservaEstoque r=reservation(p);when(pedidos.findOwnedForUpdate(9L,2L)).thenReturn(p);when(pagamentos.findByPedidoForUpdate(9L)).thenReturn(pg);when(reservas.findByPedidoForUpdate(9L)).thenReturn(r);when(reservaService.liberar(r,StatusReserva.CONSUMIDA)).thenReturn(true);service.processar(9L,true);assertEquals(StatusPedido.PAGO,p.getStatus());assertEquals(StatusPagamento.APROVADO,pg.getStatus());service.processar(9L,true);verify(reservaService,times(1)).liberar(r,StatusReserva.CONSUMIDA);}
 @Test void refusalReleasesReservationAndDoesNotConsumeStock(){Pedido p=pedido(9L);Pagamento pg=payment(p);ReservaEstoque r=reservation(p);when(pedidos.findOwnedForUpdate(9L,2L)).thenReturn(p);when(pagamentos.findByPedidoForUpdate(9L)).thenReturn(pg);when(reservas.findByPedidoForUpdate(9L)).thenReturn(r);service.processar(9L,false);verify(reservaService).liberar(r,StatusReserva.LIBERADA);assertEquals(StatusPedido.PAGAMENTO_RECUSADO,p.getStatus());assertEquals(StatusPagamento.RECUSADO,pg.getStatus());}
 @Test void expiredReservationCannotBeApproved(){Pedido p=pedido(9L);Pagamento pg=payment(p);ReservaEstoque r=reservation(p);r.setDataExpiracao(LocalDateTime.now().minusMinutes(1));when(pedidos.findOwnedForUpdate(9L,2L)).thenReturn(p);when(pagamentos.findByPedidoForUpdate(9L)).thenReturn(pg);when(reservas.findByPedidoForUpdate(9L)).thenReturn(r);service.processar(9L,true);assertEquals(StatusReserva.EXPIRADA,r.getStatus());assertEquals(StatusPedido.EXPIRADO,p.getStatus());assertEquals(StatusPagamento.RECUSADO,pg.getStatus());verify(reservaService).liberar(r,StatusReserva.EXPIRADA);}
 @Test void physicalOrderWithoutActiveReservationCannotBeApproved(){Pedido p=pedido(9L);LivroFisico book=new LivroFisico();ItemPedido item=new ItemPedido();item.setLivro(book);p.adicionarItem(item);Pagamento pg=payment(p);when(pedidos.findOwnedForUpdate(9L,2L)).thenReturn(p);when(pagamentos.findByPedidoForUpdate(9L)).thenReturn(pg);when(reservas.findByPedidoForUpdate(9L)).thenReturn(null);assertThrows(WebApplicationException.class,()->service.processar(9L,true));assertEquals(StatusPagamento.PENDENTE,pg.getStatus());verifyNoInteractions(reservaService);}
 @Test void customerCannotProcessAnotherCustomersOrder(){when(pedidos.findOwnedForUpdate(9L,2L)).thenReturn(null);assertThrows(jakarta.ws.rs.NotFoundException.class,()->service.processar(9L,true));verifyNoInteractions(pagamentos,reservas);}
 @Test void conflictingDuplicateProcessingIsRejected(){Pedido p=pedido(9L);Pagamento pg=payment(p);pg.setStatus(StatusPagamento.RECUSADO);when(pedidos.findOwnedForUpdate(9L,2L)).thenReturn(p);when(pagamentos.findByPedidoForUpdate(9L)).thenReturn(pg);assertThrows(WebApplicationException.class,()->service.processar(9L,true));}
 private Pedido pedido(long id){Pedido p=new Pedido();p.setId(id);p.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);p.setValorTotal(BigDecimal.TEN);return p;}
 private Pagamento payment(Pedido p){Pagamento pg=new Pagamento();pg.setPedido(p);pg.setStatus(StatusPagamento.PENDENTE);pg.setValor(p.getValorTotal());pg.setFormaPagamento(FormaPagamento.PIX);return pg;}
 private ReservaEstoque reservation(Pedido p){ReservaEstoque r=new ReservaEstoque();r.setPedido(p);r.setStatus(StatusReserva.ATIVA);r.setDataReserva(LocalDateTime.now().minusMinutes(1));r.setDataExpiracao(LocalDateTime.now().plusMinutes(10));return r;}
}
