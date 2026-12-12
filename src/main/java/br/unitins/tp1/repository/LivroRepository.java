package br.unitins.tp1.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import br.unitins.tp1.model.Livro;
import br.unitins.tp1.model.StatusCatalogo;
import java.util.List;  
import jakarta.persistence.LockModeType;

@ApplicationScoped

public class LivroRepository implements PanacheRepository<Livro>{
    public List<Livro> findCatalogo() {
        return find("statusCatalogo", StatusCatalogo.PUBLICADO).list();
    }

    public Livro findPublicadoById(Long id) {
        return find("id = ?1 and statusCatalogo = ?2", id, StatusCatalogo.PUBLICADO).firstResult();
    }
    public Livro findPublicadoByIdForUpdate(Long id) {
        return find("id = ?1 and statusCatalogo = ?2", id, StatusCatalogo.PUBLICADO)
                .withLock(LockModeType.PESSIMISTIC_WRITE).firstResult();
    }

    public List<Livro> findByTitulo(String titulo){
        return find("upper(titulo) like ?1 and statusCatalogo = ?2", "%" + titulo.toUpperCase() + "%", StatusCatalogo.PUBLICADO).list();
    }

    public List<Livro> findByAutor(String autor){
        return find("upper(autor) like ?1 and statusCatalogo = ?2", "%" + autor.toUpperCase() + "%", StatusCatalogo.PUBLICADO).list();
    }

    public List<Livro> findByEditora(String editora){
        return find("upper(editora.nome) like ?1 and statusCatalogo = ?2", "%" + editora.toUpperCase() + "%", StatusCatalogo.PUBLICADO).list();
    }
}
