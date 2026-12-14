package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.*;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.persistence.EntityManager;

class CadastroClienteServiceTest {
    ClienteService clientes;
    EnderecoService enderecos;
    UsuarioRepository usuarios;
    PasswordHashService hashes;
    EntityManager em;
    CadastroClienteService service;

    @BeforeEach void setup() {
        clientes=mock(ClienteService.class); enderecos=mock(EnderecoService.class);
        usuarios=mock(UsuarioRepository.class); hashes=mock(PasswordHashService.class); em=mock(EntityManager.class);
        service=new CadastroClienteService(); service.clientes=clientes; service.enderecos=enderecos;
        service.usuarios=usuarios; service.passwordHashService=hashes; service.entityManager=em;
        when(usuarios.findByEmail(anyString())).thenReturn(null);
        when(hashes.hash(anyString())).thenReturn("hash-seguro");
        doAnswer(invocation -> { Usuario u=invocation.getArgument(0); u.setId(9L); return null; }).when(usuarios).persist(any(Usuario.class));
    }

    @Test void createsSimpleAccountWithoutCpf() {
        service.simples(new CadastroSimplesDTO("Ana","ana@example.test","fictitious-pass",null));
        org.mockito.ArgumentCaptor<Usuario> captor = org.mockito.ArgumentCaptor.forClass(Usuario.class);
        verify(usuarios).persist((Usuario) captor.capture());
        assertEquals("ana@example.test", captor.getValue().getEmail());
        assertEquals("hash-seguro", captor.getValue().getSenhaHash());
        assertEquals("CLIENTE", captor.getValue().getPapel().name());
        verify(clientes).createBasico("9","Ana"); verify(em,times(2)).flush();
    }
    @Test void simpleAccountCanIncludeCpf() {
        service.simples(new CadastroSimplesDTO("Ana","ana@example.test","fictitious-pass","52998224725"));
        verify(clientes).create("9",new ClienteDTO("Ana","52998224725",null));
    }
    @Test void createsFullAccountAndAddresses() {
        var dto=new CadastroCompletoDTO("Ana","ana@example.test","fictitious-pass","52998224725","999",java.util.List.of());
        service.completo(dto);
        verify(clientes).create("9",new ClienteDTO("Ana","52998224725","999"));
        verify(usuarios).persist(any(Usuario.class));
    }
    @Test void rejectsDuplicateEmailBeforePersisting() {
        when(usuarios.findByEmail("ana@example.test")).thenReturn(new Usuario());
        assertThrows(jakarta.ws.rs.WebApplicationException.class,
                () -> service.simples(new CadastroSimplesDTO("Ana","ana@example.test","fictitious-pass",null)));
        verify(usuarios,never()).persist(any(Usuario.class));
    }
}
