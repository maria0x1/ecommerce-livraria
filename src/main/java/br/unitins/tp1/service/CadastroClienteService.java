package br.unitins.tp1.service;

import br.unitins.tp1.dto.*;
import br.unitins.tp1.model.PapelUsuario;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.time.LocalDateTime;

@ApplicationScoped
public class CadastroClienteService {
    @Inject ClienteService clientes;
    @Inject EnderecoService enderecos;
    @Inject UsuarioRepository usuarios;
    @Inject PasswordHashService passwordHashService;
    @Inject EntityManager entityManager;

    @Transactional
    public ClienteResponseDTO simples(CadastroSimplesDTO dto) {
        Usuario usuario = criarUsuarioCliente(dto.email(), dto.senha());
        ClienteResponseDTO result = dto.cpf() == null || dto.cpf().isBlank()
                ? clientes.createBasico(usuario.getId().toString(), dto.nome())
                : clientes.create(usuario.getId().toString(), new ClienteDTO(dto.nome(), dto.cpf(), null));
        entityManager.flush();
        return result;
    }

    @Transactional
    public ClienteResponseDTO completo(CadastroCompletoDTO dto) {
        Usuario usuario = criarUsuarioCliente(dto.email(), dto.senha());
        ClienteResponseDTO result = clientes.create(usuario.getId().toString(),
                new ClienteDTO(dto.nome(), dto.cpf(), dto.telefone()));
        for (EnderecoDTO endereco : dto.enderecos() == null ? java.util.List.<EnderecoDTO>of() : dto.enderecos()) {
            enderecos.create(usuario.getId().toString(), endereco);
        }
        entityManager.flush();
        return result;
    }

    private Usuario criarUsuarioCliente(String email, String senha) {
        if (usuarios.findByEmail(email) != null) {
            throw new WebApplicationException("Já existe uma conta com este e-mail.", Response.Status.CONFLICT);
        }
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setSenhaHash(passwordHashService.hash(senha));
        usuario.setPapel(PapelUsuario.CLIENTE);
        usuario.setAtivo(true);
        usuario.setCriadoEm(LocalDateTime.now());
        usuarios.persist(usuario);
        entityManager.flush();
        return usuario;
    }
}
