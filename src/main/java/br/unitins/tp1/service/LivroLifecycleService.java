package br.unitins.tp1.service;

import br.unitins.tp1.model.Livro;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.repository.HistoricoPrecoLivroRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import org.hibernate.exception.ConstraintViolationException;

@ApplicationScoped
public class LivroLifecycleService {

    @Inject
    HistoricoPrecoLivroRepository historicoPrecoLivroRepository;

    @Inject
    EntityManager entityManager;

    @Transactional
    public void publicar(Livro livro) {
        livro.publicar();
    }

    @Transactional
    public void inativar(Livro livro) {
        livro.inativar();
    }

    @Transactional
    public void excluirFisicamente(Livro livro) {
        if (historicoPrecoLivroRepository.existeParaLivro(livro.getId())) {
            throw new ConflictException(
                    "Não é possível excluir fisicamente o livro: existem registros de histórico de preços. Inative-o para preservar o histórico.");
        }

        try {
            entityManager.remove(livro);
            entityManager.flush();
        } catch (PersistenceException exception) {
            if (temViolacaoDeChaveEstrangeira(exception)) {
                throw new ConflictException(
                        "Não é possível excluir fisicamente o livro: existem registros dependentes que precisam ser preservados. Inative-o.",
                        exception);
            }
            throw exception;
        }
    }

    private boolean temViolacaoDeChaveEstrangeira(Throwable exception) {
        for (Throwable causa = exception; causa != null; causa = causa.getCause()) {
            if (causa instanceof ConstraintViolationException violacao
                    && "23503".equals(violacao.getSQLState())) {
                return true;
            }
        }
        return false;
    }
}
