package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.EstadoResponseDTO;
import br.unitins.tp1.service.EstadoService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.annotation.security.PermitAll;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/estados")
@Tag(name = "Estados")
@Produces(MediaType.APPLICATION_JSON)
public class EstadoResource {
    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(EstadoResource.class);

    @Inject
    EstadoService estadoService;

    @GET
    @PermitAll
    @Operation(summary = "Listar estados")
    public List<EstadoResponseDTO> findAll() {
        LOG.debug("Consulta pública de estados.");
        return estadoService.findAll();
    }

    @GET
    @PermitAll
    @Path("/{id}")
    @Operation(summary = "Consultar estado")
    public EstadoResponseDTO findById(@PathParam("id") Long id) {
        LOG.debugf("Consulta pública de estado id=%s.", id);
        return estadoService.findById(id);
    }
}
