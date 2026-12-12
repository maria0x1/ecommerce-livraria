package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.model.Cidade;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.repository.CidadeRepository;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.EnderecoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class EnderecoServiceImpl implements EnderecoService {

    @Inject
    EnderecoRepository enderecoRepository;

    @Inject
    ClienteRepository clienteRepository;

    @Inject
    CidadeRepository cidadeRepository;

    @Override
    @Transactional
    public EnderecoResponseDTO create(String keycloakId, EnderecoDTO dto) {
        Cliente cliente = buscarCliente(keycloakId);
        Endereco endereco = new Endereco();
        preencher(endereco, dto);
        endereco.setCliente(cliente);
        cliente.adicionarEndereco(endereco);
        enderecoRepository.persist(endereco);
        return EnderecoResponseDTO.valueOf(endereco);
    }

    @Override
    @Transactional
    public EnderecoResponseDTO updateDoTitular(String keycloakId, Long enderecoId, EnderecoDTO dto) {
        Endereco endereco = buscarEnderecoDoTitular(keycloakId, enderecoId);
        preencher(endereco, dto);
        return EnderecoResponseDTO.valueOf(endereco);
    }

    @Override
    @Transactional
    public List<EnderecoResponseDTO> listarDoTitular(String keycloakId) {
        validarClienteAtivo(keycloakId);
        return enderecoRepository.findByKeycloakId(keycloakId).stream()
                .map(EnderecoResponseDTO::valueOf)
                .toList();
    }

    @Override
    @Transactional
    public EnderecoResponseDTO buscarDoTitular(String keycloakId, Long enderecoId) {
        return EnderecoResponseDTO.valueOf(buscarEnderecoDoTitular(keycloakId, enderecoId));
    }

    @Override
    @Transactional
    public void excluirDoTitular(String keycloakId, Long enderecoId) {
        Endereco endereco = buscarEnderecoDoTitular(keycloakId, enderecoId);
        enderecoRepository.delete(endereco);
    }

    private Cliente buscarCliente(String keycloakId) {
        validarIdentidade(keycloakId);
        Cliente cliente = clienteRepository.findByKeycloakId(keycloakId);
        if (cliente == null) {
            throw new NotFoundException("Cliente não encontrado para a identidade autenticada.");
        }
        if (!cliente.isAtivo()) throw new jakarta.ws.rs.ForbiddenException("A conta do cliente estÃ¡ inativa.");
        return cliente;
    }

    private Endereco buscarEnderecoDoTitular(String keycloakId, Long enderecoId) {
        validarClienteAtivo(keycloakId);
        Endereco endereco = enderecoRepository.findByIdAndKeycloakId(enderecoId, keycloakId);
        if (endereco == null) {
            throw new NotFoundException("Endereço não encontrado para o titular autenticado.");
        }
        return endereco;
    }

    private void validarClienteAtivo(String keycloakId) {
        validarIdentidade(keycloakId);
        Cliente cliente=clienteRepository.findByKeycloakId(keycloakId);
        if(cliente==null) throw new NotFoundException("Cliente nÃ£o encontrado para a identidade autenticada.");
        if(!cliente.isAtivo()) throw new jakarta.ws.rs.ForbiddenException("A conta do cliente estÃ¡ inativa.");
    }

    private Cidade buscarCidade(Long cidadeId) {
        Cidade cidade = cidadeRepository.findById(cidadeId);
        if (cidade == null) {
            throw new NotFoundException("Cidade não encontrada.");
        }
        return cidade;
    }

    private void preencher(Endereco endereco, EnderecoDTO dto) {
        if (dto == null || dto.tipo() == null || dto.idCidade() == null) {
            throw new BadRequestException("Tipo e cidade são obrigatórios para o endereço.");
        }
        endereco.setCep(dto.cep());
        endereco.setLogradouro(dto.logradouro().trim());
        endereco.setNumero(dto.numero().trim());
        endereco.setComplemento(dto.complemento() == null || dto.complemento().isBlank()
                ? null : dto.complemento().trim());
        endereco.setBairro(dto.bairro().trim());
        endereco.setTipo(dto.tipo());
        endereco.setCidade(buscarCidade(dto.idCidade()));
    }

    private void validarIdentidade(String keycloakId) {
        if (keycloakId == null || keycloakId.isBlank()) {
            throw new BadRequestException("A identidade autenticada é obrigatória.");
        }
    }
}
