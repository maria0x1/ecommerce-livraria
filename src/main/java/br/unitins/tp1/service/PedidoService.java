package br.unitins.tp1.service;
import java.util.List;
import br.unitins.tp1.dto.*;
public interface PedidoService{
 PedidoDetalheResponseDTO checkout(CheckoutPedidoDTO dto);
 List<PedidoResumoResponseDTO> meusPedidos(int pagina,int tamanho);
 PedidoDetalheResponseDTO buscarMeuPedido(Long id);
}
