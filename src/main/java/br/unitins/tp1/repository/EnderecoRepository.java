package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Endereco;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EnderecoRepository implements PanacheRepository<Endereco> {
    public List<Endereco> findByKeycloakId(String keycloakId) {
        return find("cliente.keycloakId", keycloakId).list();
    }

    public Endereco findByIdAndKeycloakId(Long enderecoId, String keycloakId) {
        return find("id = ?1 and cliente.keycloakId = ?2", enderecoId, keycloakId).firstResult();
    }

    public long countByCidade(Long cidadeId) {
        return count("cidade.id", cidadeId);
    }
}
