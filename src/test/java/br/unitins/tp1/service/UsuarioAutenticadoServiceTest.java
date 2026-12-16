package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.model.PapelUsuario;
import java.util.Set;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.NotAuthorizedException;

class UsuarioAutenticadoServiceTest {
    @Test
    void resolvesCustomerFromVerifiedJwtSubject() {
        JsonWebToken jwt = mock(JsonWebToken.class);
        UsuarioRepository usuarios = mock(UsuarioRepository.class);
        ClienteRepository clientes = mock(ClienteRepository.class);
        UsuarioAutenticadoService service = new UsuarioAutenticadoService();
        service.jwt = jwt; service.usuarioRepository = usuarios; service.clienteRepository = clientes;

        Usuario usuario = new Usuario(); usuario.setId(123L); usuario.setAtivo(true); usuario.setPapel(PapelUsuario.CLIENTE);
        Cliente expected = new Cliente(); expected.setUsuario(usuario);
        when(jwt.getSubject()).thenReturn("123");
        when(jwt.getGroups()).thenReturn(Set.of("CLIENTE"));
        when(usuarios.findById(123L)).thenReturn(usuario);
        when(clientes.findByUsuarioId(123L)).thenReturn(expected);

        assertEquals("123", service.getSubject());
        assertSame(expected, service.getClienteAutenticado());
        verify(usuarios).findById(123L);
    }

    @Test
    void refusesAnonymousIdentity() {
        JsonWebToken jwt = mock(JsonWebToken.class);
        UsuarioAutenticadoService service = new UsuarioAutenticadoService();
        service.jwt = jwt;
        when(jwt.getSubject()).thenReturn(null);
        assertThrows(NotAuthorizedException.class, service::getSubject);
    }
}
