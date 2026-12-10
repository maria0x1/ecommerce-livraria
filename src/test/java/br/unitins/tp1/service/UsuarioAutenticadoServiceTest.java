package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.security.Principal;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.repository.ClienteRepository;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.ws.rs.NotAuthorizedException;

class UsuarioAutenticadoServiceTest {

    @Test
    void resolvesCustomerUsingTheAuthenticatedPrincipalSubject() {
        String subject = "keycloak-subject-123";
        SecurityIdentity identity = mock(SecurityIdentity.class);
        ClienteRepository repository = mock(ClienteRepository.class);
        UsuarioAutenticadoService service = new UsuarioAutenticadoService();
        service.securityIdentity = identity;
        service.clienteRepository = repository;
        Cliente expected = new Cliente();
        expected.setKeycloakId(subject);

        when(identity.isAnonymous()).thenReturn(false);
        when(identity.getPrincipal()).thenReturn((Principal) () -> subject);
        when(repository.findByKeycloakId(subject)).thenReturn(expected);

        assertEquals(subject, service.getSubject());
        assertSame(expected, service.getClienteAutenticado());
        verify(repository).findByKeycloakId(subject);
    }

    @Test
    void refusesToResolveAnonymousIdentity() {
        SecurityIdentity identity = mock(SecurityIdentity.class);
        ClienteRepository repository = mock(ClienteRepository.class);
        UsuarioAutenticadoService service = new UsuarioAutenticadoService();
        service.securityIdentity = identity;
        service.clienteRepository = repository;
        when(identity.isAnonymous()).thenReturn(true);

        assertThrows(NotAuthorizedException.class, service::getSubject);
    }
}
