package br.unitins.tp1.service;

import java.time.Instant;
import java.util.Set;

import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.TokenResponseDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotAuthorizedException;

@ApplicationScoped
public class AuthService {
    private static final long TOKEN_TTL_SECONDS = 1800;

    @Inject UsuarioRepository usuarios;

    public TokenResponseDTO login(LoginDTO dto) {
        Usuario usuario = usuarios.findByEmail(dto.email());
        if (usuario == null || !usuario.isAtivo()
                || !PasswordHashService.verify(dto.senha(), usuario.getSenhaHash())) {
            throw new NotAuthorizedException("E-mail ou senha inválidos.");
        }

        Instant agora = Instant.now();
        String token = Jwt.issuer("livraria-api")
                .audience("livraria-api")
                .subject(usuario.getId().toString())
                .groups(Set.of(usuario.getPapel().name()))
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(TOKEN_TTL_SECONDS))
                .sign();

        return new TokenResponseDTO(token, "Bearer", TOKEN_TTL_SECONDS, usuario.getId(), usuario.getPapel().name());
    }
}
