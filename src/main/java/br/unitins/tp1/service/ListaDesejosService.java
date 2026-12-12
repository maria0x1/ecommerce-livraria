package br.unitins.tp1.service;
import br.unitins.tp1.dto.ListaDesejosResponseDTO;
public interface ListaDesejosService {
 ListaDesejosResponseDTO consultar();
 ListaDesejosResponseDTO adicionar(Long livroId);
 void remover(Long livroId);
 void limpar();
}
