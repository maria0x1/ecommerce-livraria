package br.unitins.tp1.resource;
import br.unitins.tp1.service.ReservaEstoqueService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
@Path("/admin/reservas-estoque") @RolesAllowed("ADMIN") @Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Reservas de estoque (admin)", description = "Todas as operações exigem a role ADMIN.")
public class ReservaEstoqueAdminResource {
 private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(ReservaEstoqueAdminResource.class);
 @Inject ReservaEstoqueService service;
 @POST @Path("/expirar") public Map<String,Integer> expirar(){LOG.info("Expiração administrativa de reservas solicitada.");return Map.of("reservasExpiradas",service.expirarVencidas());}
}
