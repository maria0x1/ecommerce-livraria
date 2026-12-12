package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.CidadeResponseDTO;
import br.unitins.tp1.service.CidadeService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.annotation.security.PermitAll;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/cidades")
@Tag(name = "Cidades")
@Produces(MediaType.APPLICATION_JSON)
public class CidadeResource {
    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(CidadeResource.class);

    @Inject
    CidadeService cidadeService;

    @GET
    @PermitAll
    @Operation(summary = "Listar cidades")
    public List<CidadeResponseDTO> findAll() {
        LOG.debug("Consulta pública de cidades.");
        return cidadeService.findAll();
    }

    @GET
    @PermitAll
    @Path("/{id}")
    @Operation(summary = "Consultar cidade")
    public CidadeResponseDTO findById(@PathParam("id") Long id) {
        LOG.debugf("Consulta pública de cidade id=%s.", id);
        return cidadeService.findById(id);
    }
}
