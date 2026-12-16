package br.unitins.tp1.service;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.model.Usuario;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ForbiddenException;

@ApplicationScoped
public class ContaService {
    @Inject UsuarioAutenticadoService autenticado;
    @Inject PasswordHashService passwordHash;

    @Transactional
    public void alterarSenha(AlterarSenhaDTO dto) {
        Usuario usuario = autenticado.getUsuarioAutenticado();
        if (!PasswordHashService.verify(dto.senhaAtual(), usuario.getSenhaHash())) {
            throw new ForbiddenException("A senha atual está incorreta.");
        }
        usuario.setSenhaHash(passwordHash.hash(dto.novaSenha()));
    }
}
