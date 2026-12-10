package br.unitins.tp1.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.unitins.tp1.model.HistoricoPrecoLivro;
import br.unitins.tp1.model.Livro;
import br.unitins.tp1.repository.HistoricoPrecoLivroRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class HistoricoPrecoLivroService {

    @Inject
    HistoricoPrecoLivroRepository historicoRepository;

    @Transactional
    public void prepararPrecoInicial(Livro livro, BigDecimal precoInicial) {
        if (precoInicial == null || precoInicial.signum() < 0) {
            throw new IllegalArgumentException("O preço deve ser informado e não pode ser negativo.");
        }
        BigDecimal precoInicialArredondado = precoInicial.setScale(2, java.math.RoundingMode.HALF_UP);
        livro.alterarPrecoComHistorico(new HistoricoPrecoLivro(
                livro, null, precoInicialArredondado, LocalDateTime.now()));
    }

    @Transactional
    public boolean alterarPreco(Livro livro, BigDecimal novoPreco) {
        if (novoPreco == null || novoPreco.signum() < 0) {
            throw new IllegalArgumentException("O preço deve ser informado e não pode ser negativo.");
        }

        BigDecimal precoNovo = novoPreco.setScale(2, java.math.RoundingMode.HALF_UP);
        BigDecimal precoAnterior = livro.getPreco();
        if (precoAnterior != null && precoAnterior.compareTo(precoNovo) == 0) {
            return false;
        }

        HistoricoPrecoLivro historico = new HistoricoPrecoLivro(
                livro, precoAnterior, precoNovo, LocalDateTime.now());
        livro.alterarPrecoComHistorico(historico);
        historicoRepository.persist(historico);
        return true;
    }
}
