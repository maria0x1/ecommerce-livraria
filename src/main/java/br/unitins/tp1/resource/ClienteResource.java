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

@Path("/clientes/me")
@RolesAllowed("CLIENTE")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClienteResource {

    @Inject
    ClienteService clienteService;

    @Inject
    UsuarioAutenticadoService usuarioAutenticadoService;

    @POST
    public Response cadastrar(@Valid ClienteDTO dto) {
        ClienteResponseDTO cliente = clienteService.create(usuarioAutenticadoService.getSubject(), dto);
        return Response.status(Response.Status.CREATED).entity(cliente).build();
    }

    @GET
    public ClienteResponseDTO buscar() {
        return clienteService.buscarDoTitular(usuarioAutenticadoService.getSubject());
    }

    @PUT
    public ClienteResponseDTO atualizar(@Valid ClienteDTO dto) {
        return clienteService.atualizarDoTitular(usuarioAutenticadoService.getSubject(), dto);
    }

    @DELETE
    public Response desativar() {
        clienteService.desativarDoTitular(usuarioAutenticadoService.getSubject());
        return Response.noContent().build();
    }
}
