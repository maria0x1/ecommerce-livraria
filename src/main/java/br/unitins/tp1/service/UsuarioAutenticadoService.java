package br.unitins.tp1.service;

import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.repository.ClienteRepository;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.ForbiddenException;

/** Resolves the authenticated Keycloak subject and its local customer domain record. */
@ApplicationScoped
public class UsuarioAutenticadoService {

    @Inject
    SecurityIdentity securityIdentity;

    @Inject
    ClienteRepository clienteRepository;

    /** The OIDC principal is configured to use the verified JWT {@code sub} claim. */
    public String getSubject() {
        if (securityIdentity.isAnonymous() || securityIdentity.getPrincipal() == null) {
            throw new NotAuthorizedException("É necessário autenticar-se.");
        }
        String subject = securityIdentity.getPrincipal().getName();
        if (subject == null || subject.isBlank()) {
            throw new NotAuthorizedException("O token autenticado não contém um subject válido.");
        }
        return subject;
    }

    public Cliente getClienteAutenticado() {
        Cliente cliente = clienteRepository.findByKeycloakId(getSubject());
        if (cliente == null) {
            throw new NotFoundException("Não existe cadastro de cliente para a identidade autenticada.");
        }
        if (!cliente.isAtivo()) throw new ForbiddenException("A conta do cliente estÃ¡ inativa.");
        return cliente;
    }
}
