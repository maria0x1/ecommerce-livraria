package br.unitins.tp1.dto;

public record TokenResponseDTO(String accessToken, String tokenType, long expiresIn, Long usuarioId, String papel) {}
