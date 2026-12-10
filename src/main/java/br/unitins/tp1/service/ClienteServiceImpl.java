package br.unitins.tp1.service;

import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.dto.ClienteResponseDTO;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.CpfUtils;
import br.unitins.tp1.repository.ClienteRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ClienteServiceImpl implements ClienteService {

    @Inject
    ClienteRepository clienteRepository;

    @Override
    @Transactional
    public ClienteResponseDTO create(String keycloakId, ClienteDTO dto) {
        validarIdentidade(keycloakId);
        validarCpf(dto.cpf());
        Cliente jaCadastrado = clienteRepository.findByKeycloakId(keycloakId);
        if (jaCadastrado != null) {
            // POST /clientes/me can be retried safely if the first response was lost.
            return ClienteResponseDTO.valueOf(jaCadastrado);
        }
        String cpfNormalizado = CpfUtils.normalize(dto.cpf());
        if (clienteRepository.findByCpf(cpfNormalizado) != null) {
            throw new BadRequestException("O CPF informado já está cadastrado.");
        }

        Cliente cliente = new Cliente();
        cliente.setKeycloakId(keycloakId);
        atualizarDados(cliente, dto);
        cliente.setAtivo(true);
        clienteRepository.persist(cliente);
        return ClienteResponseDTO.valueOf(cliente);
    }

    @Override
    @Transactional
    public ClienteResponseDTO atualizarDoTitular(String keycloakId, ClienteDTO dto) {
        Cliente cliente = buscarEntidadeDoTitular(keycloakId);
        validarCpf(dto.cpf());
        String cpfNormalizado = CpfUtils.normalize(dto.cpf());
        Cliente existente = clienteRepository.findByCpf(cpfNormalizado);
        if (existente != null && !existente.getId().equals(cliente.getId())) {
            throw new BadRequestException("O CPF informado já está cadastrado.");
        }
        atualizarDados(cliente, dto);
        return ClienteResponseDTO.valueOf(cliente);
    }

    @Override
    @Transactional
    public ClienteResponseDTO buscarDoTitular(String keycloakId) {
        return ClienteResponseDTO.valueOf(buscarEntidadeDoTitular(keycloakId));
    }

    @Override
    @Transactional
    public void desativarDoTitular(String keycloakId) {
        buscarEntidadeDoTitular(keycloakId).setAtivo(false);
    }

    private Cliente buscarEntidadeDoTitular(String keycloakId) {
        validarIdentidade(keycloakId);
        Cliente cliente = clienteRepository.findByKeycloakId(keycloakId);
        if (cliente == null) {
            throw new NotFoundException("Cliente não encontrado para a identidade autenticada.");
        }
        return cliente;
    }

    private void atualizarDados(Cliente cliente, ClienteDTO dto) {
        cliente.setNome(dto.nome().trim());
        cliente.setCpf(dto.cpf());
        cliente.setTelefone(dto.telefone() == null || dto.telefone().isBlank() ? null : dto.telefone().trim());
    }

    private void validarIdentidade(String keycloakId) {
        if (keycloakId == null || keycloakId.isBlank()) {
            throw new BadRequestException("A identidade autenticada é obrigatória.");
        }
    }

    private void validarCpf(String cpf) {
        if (!CpfUtils.isValid(cpf)) {
            throw new BadRequestException("O CPF informado é inválido.");
        }
    }
}
