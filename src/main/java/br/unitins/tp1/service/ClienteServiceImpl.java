package br.unitins.tp1.service;

import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.dto.ClienteResponseDTO;
import br.unitins.tp1.exception.ConflictException;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.CpfUtils;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ClienteServiceImpl implements ClienteService {
    @Inject ClienteRepository clienteRepository;
    @Inject UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public ClienteResponseDTO createBasico(String usuarioId, String nome) {
        Usuario usuario = buscarUsuario(usuarioId);
        if (nome == null || nome.isBlank() || nome.length() > 120) throw new BadRequestException("Nome inválido.");
        Cliente existente = clienteRepository.findByUsuarioId(usuario.getId());
        if (existente != null) return ClienteResponseDTO.valueOf(existente);
        Cliente cliente = new Cliente();
        cliente.setUsuario(usuario);
        cliente.setNome(nome.trim());
        cliente.setAtivo(true);
        clienteRepository.persist(cliente);
        return ClienteResponseDTO.valueOf(cliente);
    }

    @Override
    @Transactional
    public ClienteResponseDTO create(String usuarioId, ClienteDTO dto) {
        return createComResultado(usuarioId, dto).cliente();
    }

    @Override
    @Transactional
    public ResultadoCriacaoCliente createComResultado(String usuarioId, ClienteDTO dto) {
        Usuario usuario = buscarUsuario(usuarioId);
        if (dto == null) throw new BadRequestException("Os dados do cliente são obrigatórios.");
        validarCpf(dto.cpf());
        Cliente jaCadastrado = clienteRepository.findByUsuarioId(usuario.getId());
        if (jaCadastrado != null) return new ResultadoCriacaoCliente(ClienteResponseDTO.valueOf(jaCadastrado), false);
        String cpfNormalizado = CpfUtils.normalize(dto.cpf());
        if (clienteRepository.findByCpf(cpfNormalizado) != null) throw new ConflictException("O CPF informado já está cadastrado.");
        Cliente cliente = new Cliente();
        cliente.setUsuario(usuario);
        atualizarDados(cliente, dto);
        cliente.setAtivo(true);
        clienteRepository.persist(cliente);
        return new ResultadoCriacaoCliente(ClienteResponseDTO.valueOf(cliente), true);
    }

    @Override
    @Transactional
    public ClienteResponseDTO atualizarDoTitular(String usuarioId, ClienteDTO dto) {
        Cliente cliente = buscarEntidadeDoTitular(usuarioId);
        validarCpf(dto.cpf());
        String cpfNormalizado = CpfUtils.normalize(dto.cpf());
        Cliente existente = clienteRepository.findByCpf(cpfNormalizado);
        if (existente != null && !existente.getId().equals(cliente.getId())) throw new ConflictException("O CPF informado já está cadastrado.");
        atualizarDados(cliente, dto);
        return ClienteResponseDTO.valueOf(cliente);
    }

    @Override
    @Transactional
    public ClienteResponseDTO buscarDoTitular(String usuarioId) {
        return ClienteResponseDTO.valueOf(buscarEntidadeDoTitular(usuarioId));
    }

    @Override
    @Transactional
    public void desativarDoTitular(String usuarioId) {
        Cliente cliente = buscarEntidadeDoTitular(usuarioId);
        cliente.setAtivo(false);
        cliente.getUsuario().setAtivo(false);
    }

    private Cliente buscarEntidadeDoTitular(String usuarioId) {
        Usuario usuario = buscarUsuario(usuarioId);
        Cliente cliente = clienteRepository.findByUsuarioId(usuario.getId());
        if (cliente == null) throw new NotFoundException("Cliente não encontrado para a identidade autenticada.");
        if (!cliente.isAtivo()) throw new ForbiddenException("A conta do cliente está inativa.");
        return cliente;
    }

    private Usuario buscarUsuario(String usuarioId) {
        if (usuarioId == null || usuarioId.isBlank()) throw new BadRequestException("A identidade autenticada é obrigatória.");
        try {
            Usuario usuario = usuarioRepository.findById(Long.valueOf(usuarioId));
            if (usuario == null) throw new NotFoundException("Usuário autenticado não encontrado.");
            if (!usuario.isAtivo()) throw new ForbiddenException("A conta está inativa.");
            return usuario;
        } catch (NumberFormatException exception) {
            throw new BadRequestException("A identidade autenticada é inválida.");
        }
    }

    private void atualizarDados(Cliente cliente, ClienteDTO dto) {
        cliente.setNome(dto.nome().trim());
        cliente.setCpf(dto.cpf());
        cliente.setTelefone(dto.telefone() == null || dto.telefone().isBlank() ? null : dto.telefone().trim());
    }

    private void validarCpf(String cpf) {
        if (!CpfUtils.isValid(cpf)) throw new BadRequestException("O CPF informado é inválido.");
    }
}
