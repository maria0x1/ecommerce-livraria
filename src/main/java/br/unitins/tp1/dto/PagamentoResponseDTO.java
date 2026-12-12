package br.unitins.tp1.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import br.unitins.tp1.model.*;
public record PagamentoResponseDTO(Long pedidoId,StatusPedido statusPedido,StatusPagamento statusPagamento,BigDecimal valor,FormaPagamento formaPagamento,LocalDateTime processadoEm){}
