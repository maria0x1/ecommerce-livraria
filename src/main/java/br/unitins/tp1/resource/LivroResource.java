package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.LivroDetalheResponseDTO;
import br.unitins.tp1.dto.LivroResumoResponseDTO;
import br.unitins.tp1.service.LivroService;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.annotation.security.PermitAll;

@Path("/livros")
@PermitAll
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)

public class LivroResource {
    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(LivroResource.class);
    @Inject
    LivroService livroService;

    @GET
    public List<LivroResumoResponseDTO> listarTudo() {
        LOG.debug("Consulta pública do catálogo.");
        return livroService.findAll();
    }

    @GET
    @Path("/buscar/{id}")

    public LivroDetalheResponseDTO buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Consulta pública de livro id=%s.", id);
        return livroService.findByID(id);
    }

    @GET
    @Path("/buscar/titulo/{titulo}")
    public List<LivroResumoResponseDTO> buscarPorTitulo(@PathParam("titulo") String titulo) {
        LOG.debug("Busca pública de catálogo por título.");
        return livroService.findByTitulo(titulo);
    }

    @GET
    @Path("/buscar/autor/{autor}")
    public List<LivroResumoResponseDTO> buscarPorAutor(@PathParam("autor") String autor) {
        LOG.debug("Busca pública de catálogo por autor.");
        return livroService.findByAutor(autor);
    }

    @GET
    @Path("/buscar/editora/{editora}")
    public List<LivroResumoResponseDTO> buscarPorEditora(@PathParam("editora") String editora) {
        LOG.debug("Busca pública de catálogo por editora.");
        return livroService.findByEditora(editora);
    }

}
