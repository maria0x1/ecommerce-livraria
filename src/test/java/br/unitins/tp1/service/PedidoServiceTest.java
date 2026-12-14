package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import br.unitins.tp1.dto.*;
import br.unitins.tp1.model.*;
import br.unitins.tp1.repository.*;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;

class PedidoServiceTest {
 UsuarioAutenticadoService usuario;LivroRepository livros;EnderecoRepository enderecos;PedidoRepository pedidos;PedidoServiceImpl service;Cliente cliente;ReservaEstoqueService reserva;PagamentoRepository pagamento;
 @BeforeEach void setup(){usuario=mock(UsuarioAutenticadoService.class);livros=mock(LivroRepository.class);enderecos=mock(EnderecoRepository.class);pedidos=mock(PedidoRepository.class);reserva=mock(ReservaEstoqueService.class);pagamento=mock(PagamentoRepository.class);service=new PedidoServiceImpl();service.usuario=usuario;service.livros=livros;service.enderecos=enderecos;service.pedidos=pedidos;service.reservaService=reserva;service.pagamentos=pagamento;cliente=new Cliente();cliente.setId(7L);Usuario titular=new Usuario();titular.setId(7L);titular.setAtivo(true);cliente.setUsuario(titular);when(usuario.getClienteAutenticado()).thenReturn(cliente);}
 @Test void digitalCheckoutUsesBackendPriceAndSnapshots(){LivroDigital book=digital(1L,"Edição atual",new BigDecimal("19.90"));when(livros.findPublicadoByIdForUpdate(1L)).thenReturn(book);var result=service.checkout(checkout(1L,3,null));assertEquals(new BigDecimal("59.70"),result.valorTotal());assertNull(result.enderecoEntrega());ArgumentCaptor<Pedido> cap=ArgumentCaptor.forClass(Pedido.class);verify(pedidos).persist(cap.capture());ItemPedido item=cap.getValue().getItens().get(0);assertEquals("Edição atual",item.getTituloLivro());assertEquals("9780000000001",item.getIsbnLivro());assertEquals(new BigDecimal("19.90"),item.getPrecoUnitario());assertEquals(new BigDecimal("59.70"),item.getSubtotal());ArgumentCaptor<Pagamento> pg=ArgumentCaptor.forClass(Pagamento.class);verify(pagamento).persist(pg.capture());assertEquals(StatusPagamento.PENDENTE,pg.getValue().getStatus());assertEquals(new BigDecimal("59.70"),pg.getValue().getValor());verify(reserva).criar(any(Pedido.class),argThat(Map::isEmpty));}
 @Test void physicalCheckoutSnapshotsOwnedAddress(){LivroFisico book=physical(2L);when(livros.findPublicadoByIdForUpdate(2L)).thenReturn(book);Endereco address=address();when(enderecos.findByIdAndUsuarioId(4L,7L)).thenReturn(address);var result=service.checkout(checkout(2L,1,4L));assertEquals("Palmas",result.enderecoEntrega().cidade());assertEquals("TO",result.enderecoEntrega().siglaEstado());verify(enderecos).findByIdAndKeycloakId(4L,"sub-cliente");verify(reserva).criar(any(Pedido.class),anyMap());}
 @Test void mixedCheckoutRequiresAndSnapshotsAddress(){when(livros.findPublicadoByIdForUpdate(1L)).thenReturn(digital(1L,"Digital",BigDecimal.TEN));when(livros.findPublicadoByIdForUpdate(2L)).thenReturn(physical(2L));when(enderecos.findByIdAndKeycloakId(4L,"sub-cliente")).thenReturn(address());assertNotNull(service.checkout(new CheckoutPedidoDTO(java.util.List.of(new CheckoutItemDTO(1L,1),new CheckoutItemDTO(2L,1)),4L)).enderecoEntrega());}
 @Test void rejectsInactiveCustomer(){when(usuario.getClienteAutenticado()).thenThrow(new ForbiddenException());assertThrows(ForbiddenException.class,()->service.checkout(checkout(1L,1,null)));verifyNoInteractions(livros,pedidos);}
 @Test void rejectsUnknownOrUnpublishedBook(){when(livros.findPublicadoByIdForUpdate(1L)).thenReturn(null);assertThrows(NotFoundException.class,()->service.checkout(checkout(1L,1,null)));}
 @Test void rejectsNonPositiveAndDuplicateQuantitiesOrBooks(){assertThrows(BadRequestException.class,()->service.checkout(checkout(1L,0,null)));assertThrows(BadRequestException.class,()->service.checkout(new CheckoutPedidoDTO(java.util.List.of(new CheckoutItemDTO(1L,1),new CheckoutItemDTO(1L,2)),null)));verifyNoInteractions(livros);}
 @Test void requiresPhysicalDeliveryAddressAndScopesAddressToOwner(){when(livros.findPublicadoByIdForUpdate(2L)).thenReturn(physical(2L));assertThrows(BadRequestException.class,()->service.checkout(checkout(2L,1,null)));when(enderecos.findByIdAndKeycloakId(4L,"sub-cliente")).thenReturn(null);assertThrows(NotFoundException.class,()->service.checkout(checkout(2L,1,4L)));}
 @Test void historyAndDetailAreScopedToAuthenticatedCustomer(){service.meusPedidos(0,20);verify(pedidos).listOwned(7L,0,20);when(pedidos.findOwned(44L,7L)).thenReturn(null);assertThrows(NotFoundException.class,()->service.buscarMeuPedido(44L));verify(pedidos).findOwned(44L,7L);}
 @Test void checkoutRunsInTransaction(){try{assertNotNull(PedidoServiceImpl.class.getMethod("checkout",CheckoutPedidoDTO.class).getAnnotation(Transactional.class));}catch(NoSuchMethodException e){fail(e);}}
 @Test void pedidoStatusRejectsArbitraryAndTerminalTransitions(){Pedido p=new Pedido();p.setStatus(StatusPedido.ABERTO);p.transicionarPara(StatusPedido.AGUARDANDO_PAGAMENTO);p.transicionarPara(StatusPedido.PAGO);assertThrows(IllegalStateException.class,()->p.transicionarPara(StatusPedido.CANCELADO));}
 private CheckoutPedidoDTO checkout(Long id,int q,Long addr){return new CheckoutPedidoDTO(java.util.List.of(new CheckoutItemDTO(id,q)),addr);}
 private LivroDigital digital(long id,String title,BigDecimal price){LivroDigital b=new LivroDigital();base(b,id,title,price);b.setIsbn("9780000000001");return b;}
 private LivroFisico physical(long id){LivroFisico b=new LivroFisico();base(b,id,"Impresso",new BigDecimal("12.00"));b.setQuantidadeEstoque(10);return b;}
 private void base(Livro l,long id,String title,BigDecimal price){l.setId(id);l.setTitulo(title);l.setAutor("Autor");l.alterarPrecoComHistorico(new HistoricoPrecoLivro(l,null,price,java.time.LocalDateTime.now()));l.setStatusCatalogo(StatusCatalogo.PUBLICADO);l.setDataPublicacao(LocalDate.now());}
 private Endereco address(){Estado e=new Estado();e.setNome("Tocantins");e.setSigla("TO");Cidade c=new Cidade();c.setNome("Palmas");c.setEstado(e);Endereco a=new Endereco();a.setCep("77000000");a.setLogradouro("Rua A");a.setNumero("1");a.setBairro("Centro");a.setTipo(TipoEndereco.CASA);a.setCidade(c);a.setCliente(cliente);return a;}
}
