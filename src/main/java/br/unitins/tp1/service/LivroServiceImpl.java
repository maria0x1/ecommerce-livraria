package br.unitins.tp1.service;

import java.util.List;
import br.unitins.tp1.dto.LivroDetalheResponseDTO;
import br.unitins.tp1.dto.LivroResumoResponseDTO;
import br.unitins.tp1.model.Livro;
import br.unitins.tp1.repository.LivroRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class LivroServiceImpl implements LivroService {

    @Inject
    LivroRepository livroRepository;

    @Override
    @Transactional
    public LivroDetalheResponseDTO findByID(Long id) {
        Livro livro = livroRepository.findPublicadoById(id);
        if (livro == null) {
            throw new NotFoundException();
        }
        return LivroDetalheResponseDTO.fromEntity(livro);
    }

    @Override
    @Transactional
    public List<LivroResumoResponseDTO> findAll() {
        return livroRepository.findCatalogo()
                .stream()
                .map(LivroResumoResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public List<LivroResumoResponseDTO> findByTitulo(String titulo) {
        return livroRepository.findByTitulo(titulo)
                .stream()
                .map(LivroResumoResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public List<LivroResumoResponseDTO> findByAutor(String autor) {
        return livroRepository.findByAutor(autor)
                .stream()
                .map(LivroResumoResponseDTO::fromEntity)
                .toList();
    }

    @Override
    @Transactional
    public List<LivroResumoResponseDTO> findByEditora(String editora) {
        return livroRepository.findByEditora(editora)
                .stream()
                .map(LivroResumoResponseDTO::fromEntity)
                .toList();
    }
}
