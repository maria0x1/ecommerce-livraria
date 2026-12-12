package br.unitins.tp1.dto;
import java.math.BigDecimal;
import br.unitins.tp1.model.ItemPedido;
public record ItemPedidoResponseDTO(Long livroId,String tituloLivro,String isbnLivro,Integer quantidade,BigDecimal precoUnitario,BigDecimal subtotal){
 public static ItemPedidoResponseDTO from(ItemPedido i){return new ItemPedidoResponseDTO(i.getLivro().getId(),i.getTituloLivro(),i.getIsbnLivro(),i.getQuantidade(),i.getPrecoUnitario(),i.getSubtotal());}
}
