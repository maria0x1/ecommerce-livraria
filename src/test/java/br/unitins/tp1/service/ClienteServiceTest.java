package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.repository.ClienteRepository;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;

class ClienteServiceTest {

    private ClienteRepository repository;
    private ClienteServiceImpl service;

    @BeforeEach
    void setUp() {
        repository = mock(ClienteRepository.class);
        service = new ClienteServiceImpl();
        service.clienteRepository = repository;
    }

    @Test
    void persistsCustomerAgainstTrustedSubjectAndNormalizesCpf() {
        when(repository.findByKeycloakId("keycloak-subject-1")).thenReturn(null);
        when(repository.findByCpf("52998224725")).thenReturn(null);
        ClienteDTO dto = new ClienteDTO("Ana Silva", "529.982.247-25", "(63) 99999-0000");

        var response = service.create("keycloak-subject-1", dto);

        var captor = org.mockito.ArgumentCaptor.forClass(Cliente.class);
        verify(repository).persist(captor.capture());
        assertEquals("keycloak-subject-1", captor.getValue().getKeycloakId());
        assertEquals("52998224725", captor.getValue().getCpf());
        assertEquals("52998224725", response.cpf());
        assertEquals(true, captor.getValue().isAtivo());
    }

    @Test
    void rejectsDuplicateCpfWithoutPersisting() {
        when(repository.findByKeycloakId("different-subject")).thenReturn(null);
        when(repository.findByCpf("52998224725")).thenReturn(new Cliente());

        assertThrows(ConflictException.class,
                () -> service.create("different-subject", new ClienteDTO("Ana Silva", "529.982.247-25", null)));
        verify(repository, never()).persist(any(Cliente.class));
    }

    @Test
    void retryForAlreadyLinkedKeycloakSubjectReturnsExistingProfileWithoutChangingIt() {
        Cliente existing = new Cliente();
        existing.setNome("Ana Silva");
        existing.setCpf("529.982.247-25");
        when(repository.findByKeycloakId("existing-subject")).thenReturn(existing);

        var response = service.create("existing-subject",
                new ClienteDTO("Outro Nome", "529.982.247-25", "999999999"));

        assertEquals("Ana Silva", response.nome());
        verify(repository, never()).persist(any(Cliente.class));
    }

    @Test
    void rejectsInvalidCpf() {
        assertThrows(BadRequestException.class,
                () -> service.create("keycloak-subject", new ClienteDTO("Ana Silva", "111.111.111-11", null)));
        verify(repository, never()).persist(any(Cliente.class));
    }

    @Test void updatesOnlyTheProfileForAuthenticatedSubject() {
        Cliente owner=new Cliente();owner.setId(4L);owner.setKeycloakId("subject-a");owner.setNome("Ana");owner.setCpf("52998224725");
        when(repository.findByKeycloakId("subject-a")).thenReturn(owner);when(repository.findByCpf("52998224725")).thenReturn(owner);
        var updated=service.atualizarDoTitular("subject-a",new ClienteDTO("Ana Nova","52998224725","123"));
        assertEquals("Ana Nova",updated.nome());assertEquals("subject-a",owner.getKeycloakId());verify(repository).findByKeycloakId("subject-a");
    }

    @Test void rejectsCpfOwnedByAnotherClientOnUpdate() {
        Cliente owner=new Cliente();owner.setId(1L);owner.setAtivo(true);when(repository.findByKeycloakId("subject-a")).thenReturn(owner);
        Cliente other=new Cliente();other.setId(2L);when(repository.findByCpf("52998224725")).thenReturn(other);
        assertThrows(ConflictException.class,()->service.atualizarDoTitular("subject-a",new ClienteDTO("Ana","52998224725",null)));
    }

    @Test void inactiveCustomerCannotEditOwnProfile() {
        Cliente owner=new Cliente();owner.setId(1L);owner.setAtivo(false);when(repository.findByKeycloakId("subject-a")).thenReturn(owner);
        assertThrows(ForbiddenException.class,()->service.atualizarDoTitular("subject-a",new ClienteDTO("Ana","52998224725",null)));
        verify(repository,never()).persist(any(Cliente.class));
    }
}
