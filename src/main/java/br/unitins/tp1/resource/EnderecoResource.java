package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.service.EnderecoService;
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
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/clientes/me/enderecos")
@RolesAllowed("CLIENTE")
@Tag(name = "Endereços do cliente", description = "Todas as operações exigem a role CLIENTE.")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EnderecoResource {

    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(EnderecoResource.class);

    @Inject
    EnderecoService enderecoService;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @POST
    public Response cadastrar(@Valid EnderecoDTO dto) {
        LOG.info("Cadastro de endereço para titular autenticado.");
        EnderecoResponseDTO endereco = enderecoService.create(getSubjectDoTitular(), dto);
        return Response.status(Response.Status.CREATED).entity(endereco).build();
    }

    @GET
    public List<EnderecoResponseDTO> listar() {
        LOG.debug("Consulta de endereços do titular autenticado.");
        return enderecoService.listarDoTitular(getSubjectDoTitular());
    }

    @GET
    @Path("/{id}")
    public EnderecoResponseDTO buscar(@PathParam("id") Long id) {
        LOG.debugf("Consulta de endereço id=%s do titular autenticado.", id);
        return enderecoService.buscarDoTitular(getSubjectDoTitular(), id);
    }

    @PUT
    @Path("/{id}")
    public EnderecoResponseDTO atualizar(@PathParam("id") Long id, @Valid EnderecoDTO dto) {
        LOG.infof("Atualização de endereço id=%s do titular autenticado.", id);
        return enderecoService.updateDoTitular(getSubjectDoTitular(), id, dto);
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        LOG.infof("Exclusão de endereço id=%s do titular autenticado.", id);
        enderecoService.excluirDoTitular(getSubjectDoTitular(), id);
        return Response.noContent().build();
    }

    private String getSubjectDoTitular() {
        Cliente cliente = usuarioAutenticadoService.getClienteAutenticado();
        return cliente.getKeycloakId();
    }
}
