package br.unitins.tp1.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.UUID;
import br.unitins.tp1.dto.*;
import br.unitins.tp1.model.*;
import br.unitins.tp1.repository.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class PedidoServiceImpl implements PedidoService {
 @Inject UsuarioAutenticadoService usuario;
 @Inject LivroRepository livros;
 @Inject EnderecoRepository enderecos;
 @Inject PedidoRepository pedidos;
 @Inject ReservaEstoqueService reservaService;
 @Inject PagamentoRepository pagamentos;

 @Override @Transactional public PedidoDetalheResponseDTO checkout(CheckoutPedidoDTO dto){
  if(dto==null||dto.itens()==null||dto.itens().isEmpty())throw new BadRequestException("O pedido deve conter itens.");
  Cliente cliente=usuario.getClienteAutenticado();
  Long usuarioId=cliente.getUsuario().getId();
  var ids=new HashSet<Long>(); Map<Long,Livro> livrosDoPedido=new HashMap<>(); boolean exigeEndereco=false; BigDecimal total=BigDecimal.ZERO;
  for(CheckoutItemDTO input:dto.itens()){
   if(input==null||input.livroId()==null||input.livroId()<=0||input.quantidade()==null||input.quantidade()<=0)throw new BadRequestException("Item ou quantidade inválida.");
   if(!ids.add(input.livroId()))throw new BadRequestException("O pedido contém livro duplicado.");
  }
  for(Long id:ids.stream().sorted().toList()){
   Livro livro=livros.findPublicadoByIdForUpdate(id);if(livro==null)throw new NotFoundException("Livro não encontrado ou indisponível para compra.");livrosDoPedido.put(id,livro);
  }
  Map<LivroFisico,Integer> quantidadesFisicas=new HashMap<>();
  for(CheckoutItemDTO input:dto.itens()){
   Livro livro=livrosDoPedido.get(input.livroId());
   if(livro instanceof LivroFisico)exigeEndereco=true;
   if(livro.getPreco()==null||livro.getPreco().signum()<0)throw new BadRequestException("Preço do produto inválido.");
   total=total.add(livro.getPreco().multiply(BigDecimal.valueOf(input.quantidade())).setScale(2,RoundingMode.HALF_UP));
   if(livro instanceof LivroFisico fisico){if(fisico.getQuantidadeDisponivel()<input.quantidade())throw new BadRequestException("Estoque insuficiente.");quantidadesFisicas.put(fisico,input.quantidade());}
  }
  Endereco endereco=null;
  if(exigeEndereco){if(dto.enderecoEntregaId()==null)throw new BadRequestException("Endereço de entrega obrigatório para produtos físicos.");endereco=enderecos.findByIdAndUsuarioId(dto.enderecoEntregaId(),usuarioId);if(endereco==null)throw new NotFoundException("Endereço de entrega não encontrado.");}
  else if(dto.enderecoEntregaId()!=null){endereco=enderecos.findByIdAndUsuarioId(dto.enderecoEntregaId(),usuarioId);if(endereco==null)throw new NotFoundException("Endereço de entrega não encontrado.");}
  Pedido pedido=new Pedido();pedido.setNumero("PED-"+UUID.randomUUID());pedido.setDataPedido(LocalDateTime.now());pedido.setValorTotal(total.setScale(2,RoundingMode.HALF_UP));pedido.setStatus(StatusPedido.ABERTO);pedido.setCliente(cliente);
  if(exigeEndereco)pedido.setEnderecoEntrega(EnderecoEntregaSnapshot.from(endereco));
  for(CheckoutItemDTO input:dto.itens()){
   Livro livro=livrosDoPedido.get(input.livroId());ItemPedido item=new ItemPedido();item.setLivro(livro);item.setQuantidade(input.quantidade());item.setPrecoUnitario(livro.getPreco().setScale(2,RoundingMode.HALF_UP));item.setSubtotal(item.getPrecoUnitario().multiply(BigDecimal.valueOf(input.quantidade())).setScale(2,RoundingMode.HALF_UP));item.setTituloLivro(livro.getTitulo());item.setIsbnLivro(livro.getIsbn());pedido.adicionarItem(item);
  }
  pedido.transicionarPara(StatusPedido.AGUARDANDO_PAGAMENTO);pedidos.persist(pedido);
  reservaService.criar(pedido,quantidadesFisicas);
  Pagamento pagamento=new Pagamento();pagamento.setPedido(pedido);pagamento.setDataCriacao(LocalDateTime.now());pagamento.setValor(pedido.getValorTotal());pagamento.setFormaPagamento(dto.formaPagamento()==null?FormaPagamento.PIX:dto.formaPagamento());pagamento.setStatus(StatusPagamento.PENDENTE);pagamentos.persist(pagamento);
  return PedidoDetalheResponseDTO.from(pedido);
 }
 @Override @Transactional public List<PedidoResumoResponseDTO> meusPedidos(int pagina,int tamanho){if(pagina<0||tamanho<1||tamanho>100)throw new BadRequestException("Parâmetros de paginação inválidos.");Cliente c=usuario.getClienteAutenticado();return pedidos.listOwned(c.getId(),pagina,tamanho).stream().map(PedidoResumoResponseDTO::from).toList();}
 @Override @Transactional public PedidoDetalheResponseDTO buscarMeuPedido(Long id){Cliente c=usuario.getClienteAutenticado();Pedido p=pedidos.findOwned(id,c.getId());if(p==null)throw new NotFoundException("Pedido não encontrado.");return PedidoDetalheResponseDTO.from(p);}
}
