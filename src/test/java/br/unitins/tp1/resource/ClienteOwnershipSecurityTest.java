package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import br.unitins.tp1.dto.ClienteResponseDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.model.TipoEndereco;
import br.unitins.tp1.service.*;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import io.quarkus.test.InjectMock;

@QuarkusTest
class ClienteOwnershipSecurityTest {
    @InjectMock ClienteService clienteService;
    @InjectMock EnderecoService enderecoService;
    @InjectMock UsuarioAutenticadoService autenticado;

    @Test @TestSecurity(user="12", roles="CLIENTE")
    void profileUsesAuthenticatedJwtSubject() {
        when(autenticado.getSubject()).thenReturn("12");
        when(clienteService.buscarDoTitular("12")).thenReturn(new ClienteResponseDTO(12L,"Ana Silva","52998224725",null,true));
        given().when().get("/clientes/me").then().statusCode(200).body("id",org.hamcrest.Matchers.equalTo(12));
        verify(clienteService).buscarDoTitular("12");
    }

    @Test @TestSecurity(user="12", roles="CLIENTE")
    void addressLookupIsScopedToAuthenticatedUser() {
        when(autenticado.getSubject()).thenReturn("12");
        when(enderecoService.buscarDoTitular("12",44L)).thenReturn(new EnderecoResponseDTO(44L,"77000000","Rua A","1",null,"Centro",TipoEndereco.CASA,7L,"Palmas","Tocantins","TO"));
        given().when().get("/clientes/me/enderecos/44").then().statusCode(200).body("id",org.hamcrest.Matchers.equalTo(44));
        verify(enderecoService).buscarDoTitular("12",44L);
    }

    @Test void clientProfileRequiresAuthentication() {
        given().when().get("/clientes/me").then().statusCode(401);
    }

    @Test @TestSecurity(user="1", roles="ADMIN")
    void adminRoleDoesNotGrantClientProfileAccess() {
        given().when().get("/clientes/me").then().statusCode(403);
    }
}
