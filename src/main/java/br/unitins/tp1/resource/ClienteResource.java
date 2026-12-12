package br.unitins.tp1.resource;

import br.unitins.tp1.dto.ClienteDTO;
import br.unitins.tp1.dto.ClienteResponseDTO;
import br.unitins.tp1.service.ClienteService;
import br.unitins.tp1.service.UsuarioAutenticadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Path("/clientes/me")
@RolesAllowed("CLIENTE")
@Tag(name = "Clientes", description = "Todas as operações exigem a role CLIENTE.")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClienteResource {

    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(ClienteResource.class);

    @Inject
    ClienteService clienteService;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @ConfigProperty(name="keycloak.admin.url") String keycloakUrl;
    @ConfigProperty(name="keycloak.admin.realm") String keycloakRealm;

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

    @GET
    @Path("/alterar-senha")
    public Response alterarSenhaNoKeycloak() {
        LOG.info("Redirecionamento do titular ao fluxo de segurança do Keycloak.");
        usuarioAutenticadoService.getClienteAutenticado();
        String url=keycloakUrl.replaceAll("/$","")+"/realms/"+URLEncoder.encode(keycloakRealm,StandardCharsets.UTF_8).replace("+","%20")+"/account/#/security/signingin";
        return Response.seeOther(URI.create(url)).build();
    }
}
