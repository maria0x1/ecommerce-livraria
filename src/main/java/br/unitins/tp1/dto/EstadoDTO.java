package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EstadoDTO(
        @NotBlank(message = "O nome do estado é obrigatório")
        @Size(max = 100)
        String nome,
        @NotBlank(message = "A sigla do estado é obrigatória")
        @Pattern(regexp = "[A-Za-z]{2}", message = "A sigla deve conter duas letras")
        String sigla) {
}
