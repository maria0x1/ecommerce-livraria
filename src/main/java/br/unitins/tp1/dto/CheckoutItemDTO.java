package br.unitins.tp1.dto;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
public record CheckoutItemDTO(@NotNull @Positive Long livroId,@NotNull @Positive Integer quantidade) {}
