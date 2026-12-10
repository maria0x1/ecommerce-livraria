package br.unitins.tp1.dto;

import br.unitins.tp1.validation.Cpf;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteDTO(
        @NotBlank(message = "O nome do cliente é obrigatório")
        @Size(max = 120, message = "O nome deve ter no máximo 120 caracteres")
        String nome,
        @NotBlank(message = "O CPF é obrigatório")
        @Cpf
        String cpf,
        @Size(max = 30, message = "O telefone deve ter no máximo 30 caracteres")
        String telefone) {
}
