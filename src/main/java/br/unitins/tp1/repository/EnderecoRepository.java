package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Endereco;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EnderecoRepository implements PanacheRepository<Endereco> {
    public List<Endereco> findByUsuarioId(Long usuarioId) {
        return find("cliente.usuario.id", usuarioId).list();
    }

    public Endereco findByIdAndUsuarioId(Long enderecoId, Long usuarioId) {
        return find("id = ?1 and cliente.usuario.id = ?2", enderecoId, usuarioId).firstResult();
    }

    public long countByCidade(Long cidadeId) {
        return count("cidade.id", cidadeId);
    }
}
