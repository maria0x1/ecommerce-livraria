package br.unitins.tp1.repository;

import br.unitins.tp1.model.HistoricoPrecoLivro;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class HistoricoPrecoLivroRepository implements PanacheRepository<HistoricoPrecoLivro> {

    public boolean existeParaLivro(Long livroId) {
        return count("livro.id", livroId) > 0;
    }
}
