package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EstadoDTO;
import br.unitins.tp1.dto.EstadoResponseDTO;
import br.unitins.tp1.model.Estado;
import br.unitins.tp1.repository.CidadeRepository;
import br.unitins.tp1.repository.EstadoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class EstadoServiceImpl implements EstadoService {

    @Inject
    EstadoRepository estadoRepository;

    @Inject
    CidadeRepository cidadeRepository;

    @Override
    @Transactional
    public EstadoResponseDTO create(EstadoDTO dto) {
        Estado estado = new Estado();
        preencher(estado, dto);
        estadoRepository.persist(estado);
        return EstadoResponseDTO.valueOf(estado);
    }

    @Override
    @Transactional
    public EstadoResponseDTO update(Long id, EstadoDTO dto) {
        Estado estado = buscarEntidade(id);
        preencher(estado, dto);
        return EstadoResponseDTO.valueOf(estado);
    }

    @Override
    @Transactional
    public List<EstadoResponseDTO> findAll() {
        return estadoRepository.listAll().stream().map(EstadoResponseDTO::valueOf).toList();
    }

    @Override
    @Transactional
    public EstadoResponseDTO findById(Long id) {
        return EstadoResponseDTO.valueOf(buscarEntidade(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        buscarEntidade(id);
        if (cidadeRepository.count("estado.id", id) > 0) {
            throw new BadRequestException("Não é possível excluir o estado: existem cidades vinculadas.");
        }
        if (!estadoRepository.deleteById(id)) {
            throw new NotFoundException();
        }
    }

    private Estado buscarEntidade(Long id) {
        Estado estado = estadoRepository.findById(id);
        if (estado == null) {
            throw new NotFoundException();
        }
        return estado;
    }

    private void preencher(Estado estado, EstadoDTO dto) {
        if (dto == null) {
            throw new BadRequestException("Os dados do estado são obrigatórios.");
        }
        estado.setNome(dto.nome().trim());
        estado.setSigla(dto.sigla());
    }
}
