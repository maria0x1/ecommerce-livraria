package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;

class ClienteServiceTest {
    private ClienteRepository repository;
    private UsuarioRepository usuarios;
    private ClienteServiceImpl service;
    private Usuario usuario;

    @BeforeEach void setUp() {
        repository=mock(ClienteRepository.class); usuarios=mock(UsuarioRepository.class);
        service=new ClienteServiceImpl(); service.clienteRepository=repository; service.usuarioRepository=usuarios;
        usuario=new Usuario(); usuario.setId(1L); usuario.setAtivo(true);
        when(usuarios.findById(1L)).thenReturn(usuario);
    }

    @Test void persistsCustomerAgainstAuthenticatedLocalUserAndNormalizesCpf() {
        when(repository.findByUsuarioId(1L)).thenReturn(null); when(repository.findByCpf("52998224725")).thenReturn(null);
        var dto=new ClienteDTO("Ana Silva","529.982.247-25","(63) 99999-0000");
        var response=service.create("1",dto);
        var captor=org.mockito.ArgumentCaptor.forClass(Cliente.class); verify(repository).persist(captor.capture());
        assertSame(usuario,captor.getValue().getUsuario()); assertEquals("52998224725",captor.getValue().getCpf());
        assertEquals("52998224725",response.cpf()); assertTrue(captor.getValue().isAtivo());
    }

    @Test void rejectsDuplicateCpfWithoutPersisting() {
        when(repository.findByUsuarioId(1L)).thenReturn(null); when(repository.findByCpf("52998224725")).thenReturn(new Cliente());
        assertThrows(ConflictException.class,()->service.create("1",new ClienteDTO("Ana","529.982.247-25",null)));
        verify(repository,never()).persist(any(Cliente.class));
    }

    @Test void retryForAlreadyLinkedUserReturnsExistingProfile() {
        Cliente existing=new Cliente(); existing.setNome("Ana Silva"); existing.setCpf("529.982.247-25");
        when(repository.findByUsuarioId(1L)).thenReturn(existing);
        var response=service.create("1",new ClienteDTO("Outro Nome","529.982.247-25","999999999"));
        assertEquals("Ana Silva",response.nome()); verify(repository,never()).persist(any(Cliente.class));
    }

    @Test void rejectsInvalidCpf() {
        assertThrows(BadRequestException.class,()->service.create("1",new ClienteDTO("Ana","111.111.111-11",null)));
        verify(repository,never()).persist(any(Cliente.class));
    }

    @Test void updatesOnlyTheProfileForAuthenticatedUser() {
        Cliente owner=new Cliente(); owner.setId(4L); owner.setUsuario(usuario); owner.setNome("Ana"); owner.setCpf("52998224725");
        when(repository.findByUsuarioId(1L)).thenReturn(owner); when(repository.findByCpf("52998224725")).thenReturn(owner);
        var updated=service.atualizarDoTitular("1",new ClienteDTO("Ana Nova","52998224725","123"));
        assertEquals("Ana Nova",updated.nome()); assertSame(usuario,owner.getUsuario()); verify(repository).findByUsuarioId(1L);
    }

    @Test void rejectsCpfOwnedByAnotherClientOnUpdate() {
        Cliente owner=new Cliente(); owner.setId(1L); owner.setUsuario(usuario);
        when(repository.findByUsuarioId(1L)).thenReturn(owner);
        Cliente other=new Cliente(); other.setId(2L); when(repository.findByCpf("52998224725")).thenReturn(other);
        assertThrows(ConflictException.class,()->service.atualizarDoTitular("1",new ClienteDTO("Ana","52998224725",null)));
    }

    @Test void inactiveCustomerCannotEditOwnProfile() {
        Cliente owner=new Cliente(); owner.setId(1L); owner.setAtivo(false); owner.setUsuario(usuario);
        when(repository.findByUsuarioId(1L)).thenReturn(owner);
        assertThrows(ForbiddenException.class,()->service.atualizarDoTitular("1",new ClienteDTO("Ana","52998224725",null)));
        verify(repository,never()).persist(any(Cliente.class));
    }
}
