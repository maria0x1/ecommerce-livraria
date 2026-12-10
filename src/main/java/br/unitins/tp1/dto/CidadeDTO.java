package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CidadeDTO(
        @NotBlank(message = "O nome da cidade é obrigatório")
        @Size(max = 120)
        String nome,
        @NotNull(message = "O estado é obrigatório")
        @Positive(message = "O ID do estado deve ser positivo")
        Long idEstado) {
}
