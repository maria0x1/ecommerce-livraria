package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.CidadeDTO;
import br.unitins.tp1.dto.CidadeResponseDTO;
import br.unitins.tp1.model.Cidade;
import br.unitins.tp1.model.Estado;
import br.unitins.tp1.repository.CidadeRepository;
import br.unitins.tp1.repository.EnderecoRepository;
import br.unitins.tp1.repository.EstadoRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class CidadeServiceImpl implements CidadeService {

    @Inject
    CidadeRepository cidadeRepository;

    @Inject
    EstadoRepository estadoRepository;

    @Inject
    EnderecoRepository enderecoRepository;

    @Override
    @Transactional
    public CidadeResponseDTO create(CidadeDTO dto) {
        Cidade cidade = new Cidade();
        preencher(cidade, dto);
        cidadeRepository.persist(cidade);
        return CidadeResponseDTO.valueOf(cidade);
    }

    @Override
    @Transactional
    public CidadeResponseDTO update(Long id, CidadeDTO dto) {
        Cidade cidade = buscarEntidade(id);
        preencher(cidade, dto);
        return CidadeResponseDTO.valueOf(cidade);
    }

    @Override
    @Transactional
    public List<CidadeResponseDTO> findAll() {
        return cidadeRepository.listAll().stream().map(CidadeResponseDTO::valueOf).toList();
    }

    @Override
    @Transactional
    public CidadeResponseDTO findById(Long id) {
        return CidadeResponseDTO.valueOf(buscarEntidade(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        buscarEntidade(id);
        if (enderecoRepository.countByCidade(id) > 0) {
            throw new BadRequestException("Não é possível excluir a cidade: existem endereços vinculados.");
        }
        if (!cidadeRepository.deleteById(id)) {
            throw new NotFoundException();
        }
    }

    private Cidade buscarEntidade(Long id) {
        Cidade cidade = cidadeRepository.findById(id);
        if (cidade == null) {
            throw new NotFoundException();
        }
        return cidade;
    }

    private void preencher(Cidade cidade, CidadeDTO dto) {
        if (dto == null || dto.idEstado() == null) {
            throw new BadRequestException("Nome e estado são obrigatórios para a cidade.");
        }
        Estado estado = estadoRepository.findById(dto.idEstado());
        if (estado == null) {
            throw new NotFoundException("Estado não encontrado.");
        }
        cidade.setNome(dto.nome().trim());
        cidade.setEstado(estado);
        estado.adicionarCidade(cidade);
    }
}
