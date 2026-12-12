package br.unitins.tp1.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;
public record PedidoResumoResponseDTO(Long id,String numero,LocalDateTime dataPedido,BigDecimal valorTotal,StatusPedido status){public static PedidoResumoResponseDTO from(Pedido p){return new PedidoResumoResponseDTO(p.getId(),p.getNumero(),p.getDataPedido(),p.getValorTotal(),p.getStatus());}}
