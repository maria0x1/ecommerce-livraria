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
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class EnderecoServiceImpl implements EnderecoService {
    @Inject EnderecoRepository enderecoRepository;
    @Inject ClienteRepository clienteRepository;
    @Inject CidadeRepository cidadeRepository;

    @Override
    @Transactional
    public EnderecoResponseDTO create(String usuarioId, EnderecoDTO dto) {
        Cliente cliente = buscarCliente(usuarioId);
        Endereco endereco = new Endereco();
        preencher(endereco, dto);
        endereco.setCliente(cliente);
        cliente.adicionarEndereco(endereco);
        enderecoRepository.persist(endereco);
        return EnderecoResponseDTO.valueOf(endereco);
    }

    @Override
    @Transactional
    public EnderecoResponseDTO updateDoTitular(String usuarioId, Long enderecoId, EnderecoDTO dto) {
        Endereco endereco = buscarEnderecoDoTitular(usuarioId, enderecoId);
        preencher(endereco, dto);
        return EnderecoResponseDTO.valueOf(endereco);
    }

    @Override
    @Transactional
    public List<EnderecoResponseDTO> listarDoTitular(String usuarioId) {
        validarClienteAtivo(usuarioId);
        return enderecoRepository.findByUsuarioId(Long.valueOf(usuarioId)).stream().map(EnderecoResponseDTO::valueOf).toList();
    }

    @Override
    @Transactional
    public EnderecoResponseDTO buscarDoTitular(String usuarioId, Long enderecoId) {
        return EnderecoResponseDTO.valueOf(buscarEnderecoDoTitular(usuarioId, enderecoId));
    }

    @Override
    @Transactional
    public void excluirDoTitular(String usuarioId, Long enderecoId) {
        enderecoRepository.delete(buscarEnderecoDoTitular(usuarioId, enderecoId));
    }

    private Cliente buscarCliente(String usuarioId) {
        validarClienteAtivo(usuarioId);
        return clienteRepository.findByUsuarioId(Long.valueOf(usuarioId));
    }

    private Endereco buscarEnderecoDoTitular(String usuarioId, Long enderecoId) {
        validarClienteAtivo(usuarioId);
        Endereco endereco = enderecoRepository.findByIdAndUsuarioId(enderecoId, Long.valueOf(usuarioId));
        if (endereco == null) throw new NotFoundException("Endereço não encontrado para o titular autenticado.");
        return endereco;
    }

    private void validarClienteAtivo(String usuarioId) {
        if (usuarioId == null || usuarioId.isBlank()) throw new BadRequestException("A identidade autenticada é obrigatória.");
        final Long id;
        try { id = Long.valueOf(usuarioId); }
        catch (NumberFormatException exception) { throw new BadRequestException("A identidade autenticada é inválida."); }
        Cliente cliente = clienteRepository.findByUsuarioId(id);
        if (cliente == null) throw new NotFoundException("Cliente não encontrado para a identidade autenticada.");
        if (!cliente.isAtivo() || !cliente.getUsuario().isAtivo()) throw new ForbiddenException("A conta do cliente está inativa.");
    }

    private Cidade buscarCidade(Long cidadeId) {
        Cidade cidade = cidadeRepository.findById(cidadeId);
        if (cidade == null) throw new NotFoundException("Cidade não encontrada.");
        return cidade;
    }

    private void preencher(Endereco endereco, EnderecoDTO dto) {
        if (dto == null || dto.tipo() == null || dto.idCidade() == null) throw new BadRequestException("Tipo e cidade são obrigatórios para o endereço.");
        endereco.setCep(dto.cep());
        endereco.setLogradouro(dto.logradouro().trim());
        endereco.setNumero(dto.numero().trim());
        endereco.setComplemento(dto.complemento() == null || dto.complemento().isBlank() ? null : dto.complemento().trim());
        endereco.setBairro(dto.bairro().trim());
        endereco.setTipo(dto.tipo());
        endereco.setCidade(buscarCidade(dto.idCidade()));
    }
}
