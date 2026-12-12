package br.unitins.tp1.service;
import br.unitins.tp1.dto.PagamentoResponseDTO;
public interface PagamentoService { PagamentoResponseDTO processar(Long pedidoId,boolean aprovado); }
