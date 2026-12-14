package br.unitins.tp1.resource;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.dto.ClienteResponseDTO;
import br.unitins.tp1.service.ClienteService;
import br.unitins.tp1.service.ContaService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/clientes/me")
@RolesAllowed("CLIENTE")
@Tag(name = "Clientes", description = "Todas as operações exigem a role CLIENTE.")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClienteResource {
    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(ClienteResource.class);
    @Inject ClienteService clienteService;
    @Inject UsuarioAutenticadoService usuarioAutenticadoService;
    @Inject ContaService contaService;

    @POST
    public Response cadastrar(@Valid ClienteDTO dto) {
        LOG.info("Cadastro/associação do perfil local ao titular autenticado.");
        var resultado = clienteService.createComResultado(usuarioAutenticadoService.getSubject(), dto);
        return Response.status(resultado.criado() ? Response.Status.CREATED : Response.Status.OK)
                .entity(resultado.cliente()).build();
    }

    @GET
    public ClienteResponseDTO buscar() {
        LOG.debug("Consulta do perfil do titular autenticado.");
        return clienteService.buscarDoTitular(usuarioAutenticadoService.getSubject());
    }

    @PUT
    public ClienteResponseDTO atualizar(@Valid ClienteDTO dto) {
        LOG.info("Atualização do perfil do titular autenticado.");
        return clienteService.atualizarDoTitular(usuarioAutenticadoService.getSubject(), dto);
    }

    @DELETE
    public Response desativar() {
        LOG.info("Desativação lógica do titular autenticado.");
        clienteService.desativarDoTitular(usuarioAutenticadoService.getSubject());
        return Response.noContent().build();
    }

    @PUT
    @Path("/senha")
    public Response alterarSenha(@Valid AlterarSenhaDTO dto) {
        LOG.info("Alteração de senha solicitada pelo titular autenticado.");
        contaService.alterarSenha(dto);
        return Response.noContent().build();
    }
}
