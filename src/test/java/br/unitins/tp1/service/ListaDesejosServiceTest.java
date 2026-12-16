package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import br.unitins.tp1.model.*;
import br.unitins.tp1.repository.*;
import jakarta.ws.rs.BadRequestException;
import br.unitins.tp1.exception.ConflictException;
import jakarta.ws.rs.NotFoundException;

class ListaDesejosServiceTest {
 private UsuarioAutenticadoService identity;
 private ListaDesejosRepository lists;
 private ItemListaDesejosRepository items;
 private LivroRepository books;
 private ListaDesejosServiceImpl service;
 private Cliente client;
 private ListaDesejos list;
 @BeforeEach void setup(){
  identity=mock(UsuarioAutenticadoService.class);lists=mock(ListaDesejosRepository.class);items=mock(ItemListaDesejosRepository.class);books=mock(LivroRepository.class);
  service=new ListaDesejosServiceImpl();service.usuarioAutenticadoService=identity;service.listaRepository=lists;service.itemRepository=items;service.livroRepository=books;
  client=new Cliente();client.setId(7L);Usuario titular=new Usuario();titular.setId(7L);titular.setAtivo(true);client.setUsuario(titular);list=new ListaDesejos();list.setId(8L);list.setCliente(client);
  when(identity.getClienteAutenticado()).thenReturn(client);when(lists.findByClienteId(7L)).thenReturn(list);
 }
 @Test void createsWishlistAutomaticallyOnFirstRead(){when(lists.findByClienteId(7L)).thenReturn(null);service.consultar();verify(lists).persist(any(ListaDesejos.class));}
 @Test void addsPublishedBookWithoutCheckingStock(){LivroFisico b=book(2L,StatusCatalogo.PUBLICADO);b.setQuantidadeEstoque(0);when(books.findById(2L)).thenReturn(b);when(items.findByListaAndLivro(8L,2L)).thenReturn(null);
  var result=service.adicionar(2L);assertEquals(1,result.itens().size());assertEquals(0,result.itens().get(0).disponibilidade());verify(items).persist(any(ItemListaDesejos.class));}
 @Test void rejectsDuplicateBook(){when(books.findById(2L)).thenReturn(book(2L,StatusCatalogo.PUBLICADO));when(items.findByListaAndLivro(8L,2L)).thenReturn(new ItemListaDesejos());assertThrows(ConflictException.class,()->service.adicionar(2L));verify(items,never()).persist(any(ItemListaDesejos.class));}
 @Test void rejectsUnknownAndUnpublishedBooks(){when(books.findById(2L)).thenReturn(null);assertThrows(NotFoundException.class,()->service.adicionar(2L));when(books.findById(3L)).thenReturn(book(3L,StatusCatalogo.RASCUNHO));assertThrows(BadRequestException.class,()->service.adicionar(3L));}
 @Test void removesOnlyItemForAuthenticatedWishlist(){ItemListaDesejos item=new ItemListaDesejos();when(items.findByListaAndLivro(8L,2L)).thenReturn(item);service.remover(2L);verify(items).delete(item);}
 @Test void clearsOnlyAuthenticatedWishlistItems(){when(items.delete("listaDesejos.id",8L)).thenReturn(1L);service.limpar();verify(items).delete("listaDesejos.id",8L);}
 @Test void rejectsInactiveClient(){client.setAtivo(false);assertThrows(jakarta.ws.rs.ForbiddenException.class,()->service.consultar());verifyNoInteractions(lists);}
 @Test void aDifferentClientsWishlistCannotBeSelected(){service.consultar();verify(lists).findByClienteId(7L);verify(lists,never()).findByClienteId(99L);}
 private LivroFisico book(long id,StatusCatalogo status){LivroFisico b=new LivroFisico();b.setId(id);b.setTitulo("Livro");b.setAutor("Autor");b.alterarPrecoComHistorico(new HistoricoPrecoLivro(b,null,java.math.BigDecimal.ONE,java.time.LocalDateTime.now()));b.setQuantidadeEstoque(2);b.setStatusCatalogo(status);return b;}
}
