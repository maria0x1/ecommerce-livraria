package br.unitins.tp1.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
public record SolicitacaoRecuperacaoSenhaDTO(@NotBlank @Email String email) {}
