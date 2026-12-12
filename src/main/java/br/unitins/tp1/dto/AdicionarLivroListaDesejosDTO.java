package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AdicionarLivroListaDesejosDTO(@NotNull @Positive Long livroId) {}
