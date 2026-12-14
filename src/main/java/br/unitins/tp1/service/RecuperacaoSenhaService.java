package br.unitins.tp1.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import org.jboss.logging.Logger;

@ApplicationScoped
public class RecuperacaoSenhaService {
    private static final Logger LOG = Logger.getLogger(RecuperacaoSenhaService.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    @Inject UsuarioRepository usuarios;
    @Inject PasswordHashService passwordHash;
    @Inject Mailer mailer;

    @Transactional
    public void solicitar(String email) {
        Usuario usuario = usuarios.findByEmail(email);
        if (usuario == null || !usuario.isAtivo()) return;

        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        usuario.setTokenRecuperacaoHash(hashToken(token));
        usuario.setTokenRecuperacaoExpiraEm(LocalDateTime.now().plusMinutes(20));
        try {
            mailer.send(Mail.withText(usuario.getEmail(), "Redefinição de senha",
                    "Use este token no endpoint /cadastro/clientes/redefinir-senha. Validade: 20 minutos.\nToken: " + token));
        } catch (RuntimeException exception) {
            LOG.warn("Não foi possível enviar a mensagem de recuperação de senha.");
        }
    }

    @Transactional
    public void redefinir(RedefinirSenhaDTO dto) {
        String hash = hashToken(dto.token());
        Usuario usuario = usuarios.findByTokenRecuperacaoHash(hash);
        if (usuario == null || usuario.getTokenRecuperacaoExpiraEm() == null
                || usuario.getTokenRecuperacaoExpiraEm().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("Token de recuperação inválido ou expirado.");
        }
        usuario.setSenhaHash(passwordHash.hash(dto.novaSenha()));
        usuario.setTokenRecuperacaoHash(null);
        usuario.setTokenRecuperacaoExpiraEm(null);
    }

    private String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
        } catch (Exception exception) {
            throw new IllegalStateException("Não foi possível processar o token de recuperação.", exception);
        }
    }
}
