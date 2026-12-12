package br.unitins.tp1.dto;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.NotNull;
import br.unitins.tp1.model.FormaPagamento;
public record CheckoutPedidoDTO(@NotEmpty List<@Valid CheckoutItemDTO> itens,@Positive Long enderecoEntregaId,@NotNull FormaPagamento formaPagamento) {
 public CheckoutPedidoDTO(List<@Valid CheckoutItemDTO> itens,Long enderecoEntregaId){this(itens,enderecoEntregaId,FormaPagamento.PIX);}
}
