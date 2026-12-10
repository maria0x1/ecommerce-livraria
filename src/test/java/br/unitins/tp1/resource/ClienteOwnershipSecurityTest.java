package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.ClienteResponseDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.model.Cliente;
import br.unitins.tp1.model.TipoEndereco;
import br.unitins.tp1.service.ClienteService;
import br.unitins.tp1.service.EnderecoService;
import br.unitins.tp1.repository.ClienteRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.InjectMock;

@QuarkusTest
class ClienteOwnershipSecurityTest {

    @InjectMock
    ClienteService clienteService;

    @InjectMock
    EnderecoService enderecoService;

    @InjectMock
    ClienteRepository clienteRepository;

    @Test
    @TestSecurity(user = "keycloak-subject-cliente-a", roles = "CLIENTE")
    void clienteResourceUsesAuthenticatedSubjectToResolveItsProfile() {
        when(clienteService.buscarDoTitular("keycloak-subject-cliente-a"))
                .thenReturn(new ClienteResponseDTO(12L, "Ana Silva", "52998224725", null, true));

        given().when().get("/clientes/me").then().statusCode(200)
                .body("id", org.hamcrest.Matchers.equalTo(12));

        verify(clienteService).buscarDoTitular("keycloak-subject-cliente-a");
    }

    @Test
    @TestSecurity(user = "keycloak-subject-cliente-a", roles = "CLIENTE")
    void addressLookupIsScopedToTheAuthenticatedCustomersSubject() {
        Cliente owner = new Cliente();
        owner.setKeycloakId("keycloak-subject-cliente-a");
        when(clienteRepository.findByKeycloakId("keycloak-subject-cliente-a")).thenReturn(owner);
        when(enderecoService.buscarDoTitular("keycloak-subject-cliente-a", 44L))
                .thenReturn(new EnderecoResponseDTO(44L, "77000000", "Rua A", "1", null,
                        "Centro", TipoEndereco.CASA, 7L, "Palmas", "Tocantins", "TO"));

        given().when().get("/clientes/me/enderecos/44").then().statusCode(200)
                .body("id", org.hamcrest.Matchers.equalTo(44));

        verify(enderecoService).buscarDoTitular("keycloak-subject-cliente-a", 44L);
    }

    @Test
    void clientProfileRequiresAuthentication() {
        given().when().get("/clientes/me").then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "admin-teste", roles = "ADMIN")
    void adminRoleDoesNotGrantClientProfileAccess() {
        given().when().get("/clientes/me").then().statusCode(403);
    }
}
