package br.unitins.tp1.repository;
import br.unitins.tp1.model.*;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
@ApplicationScoped public class ListaDesejosRepository implements PanacheRepository<ListaDesejos> {
 public ListaDesejos findByClienteId(Long id){return find("cliente.id",id).firstResult();}
}
