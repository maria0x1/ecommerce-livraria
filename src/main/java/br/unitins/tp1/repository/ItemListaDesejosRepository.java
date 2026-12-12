package br.unitins.tp1.repository;
import br.unitins.tp1.model.ItemListaDesejos;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
@ApplicationScoped public class ItemListaDesejosRepository implements PanacheRepository<ItemListaDesejos> {
 public ItemListaDesejos findByListaAndLivro(Long listaId,Long livroId){return find("listaDesejos.id = ?1 and livro.id = ?2",listaId,livroId).firstResult();}
 public java.util.List<ItemListaDesejos> findByLista(Long listaId){return list("listaDesejos.id",listaId);}
}
