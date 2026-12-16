package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RedefinirSenhaDTO(@NotBlank String token, @NotBlank @Size(min = 8, max = 128) String novaSenha) {}
