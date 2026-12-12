package br.unitins.tp1.resource;
import java.util.List;
import br.unitins.tp1.dto.*;
import br.unitins.tp1.service.PedidoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/pedidos") @RolesAllowed("CLIENTE") @Consumes(MediaType.APPLICATION_JSON) @Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Pedidos", description = "Todas as operações exigem a role CLIENTE.")
public class PedidoResource{
 private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(PedidoResource.class);
 @Inject PedidoService service;
 @Inject br.unitins.tp1.service.PagamentoService pagamentoService;
 @POST @Path("/checkout") public Response checkout(@Valid CheckoutPedidoDTO dto){LOG.info("Checkout solicitado pelo cliente autenticado.");return Response.status(Response.Status.CREATED).entity(service.checkout(dto)).build();}
 @POST @Path("/me/{id}/pagamento") public PagamentoResponseDTO processarPagamento(@PathParam("id") Long id,@Valid ProcessarPagamentoDTO dto){LOG.infof("Processamento simulado solicitado para pedido id=%s.",id);return pagamentoService.processar(id,dto.aprovado());}
 @GET @Path("/me") public List<PedidoResumoResponseDTO> meusPedidos(@QueryParam("pagina") @DefaultValue("0") int pagina,@QueryParam("tamanho") @DefaultValue("20") int tamanho){LOG.debug("Consulta de pedidos do cliente autenticado.");return service.meusPedidos(pagina,tamanho);}
 @GET @Path("/me/{id}") public PedidoDetalheResponseDTO buscar(@PathParam("id") Long id){LOG.debugf("Consulta do pedido id=%s do cliente autenticado.",id);return service.buscarMeuPedido(id);}
}
