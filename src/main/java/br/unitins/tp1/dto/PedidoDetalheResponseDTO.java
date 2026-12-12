package br.unitins.tp1.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;
public record PedidoDetalheResponseDTO(Long id,String numero,LocalDateTime dataPedido,BigDecimal valorTotal,StatusPedido status,List<ItemPedidoResponseDTO> itens,EnderecoEntregaResponseDTO enderecoEntrega){
 public record EnderecoEntregaResponseDTO(String cep,String logradouro,String numero,String complemento,String bairro,String tipo,String cidade,String estado,String siglaEstado){}
 public static PedidoDetalheResponseDTO from(Pedido p){var e=p.getEnderecoEntrega();var snapshot=e==null?null:new EnderecoEntregaResponseDTO(e.getCep(),e.getLogradouro(),e.getNumero(),e.getComplemento(),e.getBairro(),e.getTipo(),e.getCidade(),e.getEstado(),e.getSiglaEstado());return new PedidoDetalheResponseDTO(p.getId(),p.getNumero(),p.getDataPedido(),p.getValorTotal(),p.getStatus(),p.getItens().stream().map(ItemPedidoResponseDTO::from).toList(),snapshot);}
}
