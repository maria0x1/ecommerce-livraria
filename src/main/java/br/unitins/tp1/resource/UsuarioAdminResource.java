package br.unitins.tp1.resource;

import java.util.List;

import br.unitins.tp1.dto.UsuarioAdminResponseDTO;
import br.unitins.tp1.service.UsuarioAdminService;
import jakarta.inject.Inject;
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
import jakarta.ws.rs.core.Response.Status;
import java.util.Map;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;

@Path("/usuarios-admin")
@RolesAllowed("ADMIN")
@Tag(name = "Usuários administrativos", description = "Todas as operações exigem a role ADMIN.")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UsuarioAdminResource {
    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(UsuarioAdminResource.class);

    @Inject
    UsuarioAdminService usuarioAdminService;

    @POST
    @Operation(summary = "Criar usuário administrativo")
    @APIResponse(responseCode = "410", description = "Gerenciamento de contas antigas está desativado")
    public Response create() {
        LOG.warn("Tentativa de criar conta administrativa pelo cadastro legado.");
        return legadoSomenteLeitura();
    }

    @GET
    @Operation(summary = "Listar usuários administrativos")
    @APIResponse(responseCode = "200", description = "Usuários",
            content = @Content(schema = @Schema(type = SchemaType.ARRAY, implementation = UsuarioAdminResponseDTO.class)))
    public Response findAll() {
        LOG.debug("Consulta de registros administrativos legados.");
        List<UsuarioAdminResponseDTO> usuarios = usuarioAdminService.findAll();
        return Response.ok(usuarios).build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Consultar usuário administrativo")
    @APIResponse(responseCode = "200", description = "Usuário encontrado",
            content = @Content(schema = @Schema(implementation = UsuarioAdminResponseDTO.class)))
    public Response findById(@PathParam("id") Long id) {
        LOG.debugf("Consulta de registro administrativo legado id=%s.", id);
        return Response.ok(usuarioAdminService.findById(id)).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Atualizar usuário administrativo")
    @APIResponse(responseCode = "410", description = "Gerenciamento de contas antigas está desativado")
    public Response update(@PathParam("id") Long id) {
        LOG.warnf("Tentativa de alterar registro administrativo legado id=%s.", id);
        return legadoSomenteLeitura();
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Remover usuário administrativo")
    @APIResponse(responseCode = "410", description = "Os registros legados são preservados durante a migração")
    public Response delete(@PathParam("id") Long id) {
        LOG.warnf("Tentativa de excluir registro administrativo legado id=%s.", id);
        return legadoSomenteLeitura();
    }

    private Response legadoSomenteLeitura() {
        return Response.status(Status.GONE)
                .entity(Map.of("detail", "Contas administrativas são gerenciadas pelo módulo de identidade local."))
                .build();
    }
}
