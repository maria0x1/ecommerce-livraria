package br.unitins.tp1.resource;

import br.unitins.tp1.dto.*;
import br.unitins.tp1.service.CadastroClienteService;
import br.unitins.tp1.service.RecuperacaoSenhaService;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/cadastro/clientes")
@PermitAll
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CadastroClienteResource {
    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(CadastroClienteResource.class);
    @Inject CadastroClienteService cadastro;
    @Inject RecuperacaoSenhaService recuperacao;

    public record RespostaRecuperacao(String mensagem) {}

    @POST
    @Path("/simples")
    public Response simples(@Valid CadastroSimplesDTO dto) {
        LOG.info("Solicitado cadastro simples de cliente.");
        return Response.status(Response.Status.CREATED).entity(cadastro.simples(dto)).build();
    }

    @POST
    @Path("/completo")
    public Response completo(@Valid CadastroCompletoDTO dto) {
        LOG.info("Solicitado cadastro completo de cliente.");
        return Response.status(Response.Status.CREATED).entity(cadastro.completo(dto)).build();
    }

    @POST
    @Path("/recuperar-senha")
    public RespostaRecuperacao recuperar(@Valid SolicitacaoRecuperacaoSenhaDTO dto) {
        LOG.info("Solicitada recuperação de senha; resposta genérica para evitar enumeração de contas.");
        recuperacao.solicitar(dto.email());
        return new RespostaRecuperacao("Se a conta existir, você receberá instruções para redefinir a senha.");
    }

    @POST
    @Path("/redefinir-senha")
    public Response redefinir(@Valid RedefinirSenhaDTO dto) {
        LOG.info("Solicitada redefinição de senha por token.");
        recuperacao.redefinir(dto);
        return Response.noContent().build();
    }
}
