package br.unitins.tp1.service;

import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.ClienteRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
public class UsuarioAutenticadoService {

    @Inject JsonWebToken jwt;
    @Inject UsuarioRepository usuarioRepository;
    @Inject ClienteRepository clienteRepository;

    public String getSubject() {
        if (jwt == null || jwt.getSubject() == null || jwt.getSubject().isBlank()) {
            throw new NotAuthorizedException("É necessário autenticar-se.");
        }
        return jwt.getSubject();
    }

    public Usuario getUsuarioAutenticado() {
        final Long id;
        try {
            id = Long.valueOf(getSubject());
        } catch (NumberFormatException exception) {
            throw new NotAuthorizedException("O token não contém uma identidade válida.");
        }
        Usuario usuario = usuarioRepository.findById(id);
        if (usuario == null) throw new NotAuthorizedException("A conta autenticada não foi encontrada.");
        if (!usuario.isAtivo()) throw new ForbiddenException("A conta está inativa.");
        if (jwt.getGroups() == null || !jwt.getGroups().contains(usuario.getPapel().name())) {
            throw new ForbiddenException("O papel da conta não corresponde às permissões do token.");
        }
        return usuario;
    }

    public Cliente getClienteAutenticado() {
        Usuario usuario = getUsuarioAutenticado();
        Cliente cliente = clienteRepository.findByUsuarioId(usuario.getId());
        if (cliente == null) throw new NotFoundException("Não existe perfil de cliente para a identidade autenticada.");
        if (!cliente.isAtivo()) throw new ForbiddenException("A conta do cliente está inativa.");
        return cliente;
    }
}
