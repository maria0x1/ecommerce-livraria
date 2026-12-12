package br.unitins.tp1.service;

import java.time.LocalDateTime;
import br.unitins.tp1.dto.ListaDesejosResponseDTO;
import br.unitins.tp1.model.*;
import br.unitins.tp1.repository.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ListaDesejosServiceImpl implements ListaDesejosService {
 @Inject UsuarioAutenticadoService usuarioAutenticadoService;
 @Inject ListaDesejosRepository listaRepository;
 @Inject ItemListaDesejosRepository itemRepository;
 @Inject LivroRepository livroRepository;

 @Override @Transactional public ListaDesejosResponseDTO consultar(){return ListaDesejosResponseDTO.fromEntity(obterOuCriar());}
 @Override @Transactional public ListaDesejosResponseDTO adicionar(Long livroId){
  if(livroId==null||livroId<=0) throw new BadRequestException("Identificador do livro inválido.");
  ListaDesejos lista=obterOuCriar();
  Livro livro=livroRepository.findById(livroId);
  if(livro==null) throw new NotFoundException("Livro não encontrado.");
  if(!livro.podeSerAdicionadoACompra()) throw new BadRequestException("Somente livros publicados podem ser adicionados.");
  if(itemRepository.findByListaAndLivro(lista.getId(),livroId)!=null) throw new br.unitins.tp1.exception.ConflictException("Este livro já está na lista de desejos.");
  ItemListaDesejos item=new ItemListaDesejos(); item.setLivro(livro); item.setDataAdicao(LocalDateTime.now()); lista.adicionar(item);
  itemRepository.persist(item);
  return ListaDesejosResponseDTO.fromEntity(lista);
 }
 @Override @Transactional public void remover(Long livroId){
  if(livroId==null||livroId<=0) throw new BadRequestException("Identificador do livro inválido.");
  ListaDesejos lista=obterOuCriar(); ItemListaDesejos item=itemRepository.findByListaAndLivro(lista.getId(),livroId);
  if(item==null) throw new NotFoundException("Livro não encontrado na lista de desejos.");
  lista.remover(item); itemRepository.delete(item);
 }
 @Override @Transactional public void limpar(){ListaDesejos lista=obterOuCriar(); itemRepository.delete("listaDesejos.id",lista.getId()); lista.getItens().clear();}
 private ListaDesejos obterOuCriar(){
  Cliente cliente=usuarioAutenticadoService.getClienteAutenticado();
  if(!cliente.isAtivo()) throw new jakarta.ws.rs.ForbiddenException("Conta de cliente inativa.");
  ListaDesejos lista=listaRepository.findByClienteId(cliente.getId());
  if(lista==null){lista=new ListaDesejos();lista.setCliente(cliente);lista.setDataCriacao(LocalDateTime.now());listaRepository.persist(lista);}
  return lista;
 }
}
