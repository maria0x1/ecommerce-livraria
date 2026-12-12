package br.unitins.tp1.resource;
import br.unitins.tp1.dto.*;
import br.unitins.tp1.service.ListaDesejosService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/lista-desejos") @RolesAllowed("CLIENTE") @Produces(MediaType.APPLICATION_JSON) @Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Lista de desejos", description = "Todas as operações exigem a role CLIENTE.")
public class ListaDesejosResource {
 private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(ListaDesejosResource.class);
 @Inject ListaDesejosService service;
 @GET public ListaDesejosResponseDTO consultar(){LOG.debug("Consulta da lista de desejos do titular autenticado.");return service.consultar();}
 @POST @Path("/itens") public Response adicionar(@Valid AdicionarLivroListaDesejosDTO dto){LOG.infof("Adição de livro id=%s à lista de desejos do titular autenticado.",dto.livroId());return Response.status(Response.Status.CREATED).entity(service.adicionar(dto.livroId())).build();}
 @DELETE @Path("/itens/{livroId}") public Response remover(@PathParam("livroId") Long livroId){LOG.infof("Remoção de livro id=%s da lista de desejos do titular autenticado.",livroId);service.remover(livroId);return Response.noContent().build();}
 @DELETE @Path("/itens") public Response limpar(){LOG.info("Limpeza da lista de desejos do titular autenticado.");service.limpar();return Response.noContent().build();}
}
