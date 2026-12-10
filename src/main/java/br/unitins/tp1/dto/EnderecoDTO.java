package br.unitins.tp1.dto;

import br.unitins.tp1.model.TipoEndereco;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record EnderecoDTO(
        @NotBlank(message = "O CEP é obrigatório")
        @Pattern(regexp = "[0-9.\\-\\s]+", message = "O CEP deve conter apenas números e formatação usual")
        @Size(max = 9, message = "O CEP deve ter no máximo 9 caracteres")
        String cep,
        @NotBlank(message = "O logradouro é obrigatório")
        @Size(max = 150)
        String logradouro,
        @NotBlank(message = "O número é obrigatório")
        @Size(max = 20)
        String numero,
        @Size(max = 100)
        String complemento,
        @NotBlank(message = "O bairro é obrigatório")
        @Size(max = 100)
        String bairro,
        @NotNull(message = "O tipo de endereço é obrigatório")
        TipoEndereco tipo,
        @NotNull(message = "A cidade é obrigatória")
        @Positive(message = "O ID da cidade deve ser positivo")
        Long idCidade) {
}
