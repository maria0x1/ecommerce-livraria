package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.model.Cidade;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Estado;
import br.unitins.tp1.model.TipoEndereco;
import br.unitins.tp1.repository.CidadeRepository;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.EnderecoRepository;
import jakarta.ws.rs.NotFoundException;

class EnderecoServiceTest {

    private EnderecoRepository enderecoRepository;
    private ClienteRepository clienteRepository;
    private CidadeRepository cidadeRepository;
    private EnderecoServiceImpl service;

    @BeforeEach
    void setUp() {
        enderecoRepository = mock(EnderecoRepository.class);
        clienteRepository = mock(ClienteRepository.class);
        cidadeRepository = mock(CidadeRepository.class);
        service = new EnderecoServiceImpl();
        service.enderecoRepository = enderecoRepository;
        service.clienteRepository = clienteRepository;
        service.cidadeRepository = cidadeRepository;
    }

    @Test
    void persistsAddressWithOwnerResolvedFromTrustedSubjectAndManagedCity() {
        String subject = "keycloak-subject-9";
        Cliente cliente = new Cliente();
        cliente.setKeycloakId(subject);
        Cidade cidade = new Cidade();
        cidade.setId(45L);
        cidade.setNome("Palmas");
        Estado estado = new Estado();
        estado.setNome("Tocantins");
        estado.setSigla("TO");
        cidade.setEstado(estado);
        when(clienteRepository.findByKeycloakId(subject)).thenReturn(cliente);
        when(cidadeRepository.findById(45L)).thenReturn(cidade);

        service.create(subject, new EnderecoDTO(
                "77000-000", "Rua das Flores", "42", "Apto 2", "Centro", TipoEndereco.CASA, 45L));

        var captor = org.mockito.ArgumentCaptor.forClass(Endereco.class);
        verify(enderecoRepository).persist(captor.capture());
        assertSame(cliente, captor.getValue().getCliente());
        assertSame(cidade, captor.getValue().getCidade());
        org.junit.jupiter.api.Assertions.assertEquals("77000000", captor.getValue().getCep());
        org.junit.jupiter.api.Assertions.assertEquals(1, cliente.getEnderecos().size());
        org.junit.jupiter.api.Assertions.assertEquals(1, cidade.getEnderecos().size());
    }

    @Test
    void addressLookupAlwaysScopesTheRepositoryQueryToTheAuthenticatedSubject() {
        String subject = "keycloak-subject-owner";
        Cliente owner = new Cliente(); owner.setKeycloakId(subject); owner.setAtivo(true);
        when(clienteRepository.findByKeycloakId(subject)).thenReturn(owner);
        Endereco endereco = enderecoDeTeste(subject);
        when(enderecoRepository.findByIdAndKeycloakId(45L, subject)).thenReturn(endereco);

        service.buscarDoTitular(subject, 45L);

        verify(enderecoRepository).findByIdAndKeycloakId(45L, subject);
    }

    @Test
    void addressOwnedByAnotherSubjectIsNotFound() {
        Cliente owner = new Cliente(); owner.setKeycloakId("different-subject"); owner.setAtivo(true);
        when(clienteRepository.findByKeycloakId("different-subject")).thenReturn(owner);
        when(enderecoRepository.findByIdAndKeycloakId(45L, "different-subject")).thenReturn(null);

        assertThrows(NotFoundException.class,
                () -> service.buscarDoTitular("different-subject", 45L));

        verify(enderecoRepository).findByIdAndKeycloakId(45L, "different-subject");
    }

    private Endereco enderecoDeTeste(String subject) {
        Cliente cliente = new Cliente();
        cliente.setKeycloakId(subject);
        Estado estado = new Estado();
        estado.setNome("Tocantins");
        estado.setSigla("TO");
        Cidade cidade = new Cidade();
        cidade.setId(7L);
        cidade.setNome("Palmas");
        cidade.setEstado(estado);
        Endereco endereco = new Endereco();
        endereco.setCliente(cliente);
        endereco.setCidade(cidade);
        endereco.setTipo(TipoEndereco.CASA);
        endereco.setCep("77000000");
        endereco.setLogradouro("Rua A");
        endereco.setNumero("1");
        endereco.setBairro("Centro");
        return endereco;
    }
}
