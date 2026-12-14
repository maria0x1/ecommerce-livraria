package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.model.*;
import br.unitins.tp1.repository.*;
import jakarta.ws.rs.NotFoundException;

class EnderecoServiceTest {
    private EnderecoRepository enderecoRepository;
    private ClienteRepository clienteRepository;
    private CidadeRepository cidadeRepository;
    private EnderecoServiceImpl service;
    private Cliente cliente;
    private Usuario usuario;

    @BeforeEach void setUp() {
        enderecoRepository=mock(EnderecoRepository.class); clienteRepository=mock(ClienteRepository.class);
        cidadeRepository=mock(CidadeRepository.class); service=new EnderecoServiceImpl();
        service.enderecoRepository=enderecoRepository; service.clienteRepository=clienteRepository; service.cidadeRepository=cidadeRepository;
        usuario=new Usuario(); usuario.setId(9L); usuario.setAtivo(true);
        cliente=new Cliente(); cliente.setUsuario(usuario); cliente.setAtivo(true);
        when(clienteRepository.findByUsuarioId(9L)).thenReturn(cliente);
    }

    @Test void persistsAddressWithOwnerResolvedFromLocalUserAndManagedCity() {
        Cidade cidade=new Cidade(); cidade.setId(45L); cidade.setNome("Palmas");
        Estado estado=new Estado(); estado.setNome("Tocantins"); estado.setSigla("TO"); cidade.setEstado(estado);
        when(cidadeRepository.findById(45L)).thenReturn(cidade);
        service.create("9",new EnderecoDTO("77000-000","Rua das Flores","42","Apto 2","Centro",TipoEndereco.CASA,45L));
        var captor=org.mockito.ArgumentCaptor.forClass(Endereco.class); verify(enderecoRepository).persist(captor.capture());
        assertSame(cliente,captor.getValue().getCliente()); assertSame(cidade,captor.getValue().getCidade());
        assertEquals("77000000",captor.getValue().getCep()); assertEquals(1,cliente.getEnderecos().size());
    }

    @Test void addressLookupAlwaysScopesQueryToAuthenticatedUser() {
        Endereco endereco=enderecoDeTeste();
        when(enderecoRepository.findByIdAndUsuarioId(45L,9L)).thenReturn(endereco);
        service.buscarDoTitular("9",45L);
        verify(enderecoRepository).findByIdAndUsuarioId(45L,9L);
    }

    @Test void addressOwnedByAnotherUserIsNotFound() {
        when(enderecoRepository.findByIdAndUsuarioId(45L,9L)).thenReturn(null);
        assertThrows(NotFoundException.class,()->service.buscarDoTitular("9",45L));
        verify(enderecoRepository).findByIdAndUsuarioId(45L,9L);
    }

    private Endereco enderecoDeTeste() {
        Estado estado=new Estado(); estado.setNome("Tocantins"); estado.setSigla("TO");
        Cidade cidade=new Cidade(); cidade.setId(7L); cidade.setNome("Palmas"); cidade.setEstado(estado);
        Endereco endereco=new Endereco(); endereco.setCliente(cliente); endereco.setCidade(cidade);
        endereco.setTipo(TipoEndereco.CASA); endereco.setCep("77000000"); endereco.setLogradouro("Rua A");
        endereco.setNumero("1"); endereco.setBairro("Centro"); return endereco;
    }
}
