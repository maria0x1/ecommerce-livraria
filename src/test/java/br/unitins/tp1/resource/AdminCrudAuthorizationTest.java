package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.unitins.tp1.service.LivroFisicoService;
import br.unitins.tp1.service.LivroService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;

@QuarkusTest
class AdminCrudAuthorizationTest {

    @InjectMock LivroFisicoService fisicos;
    @InjectMock LivroService catalogo;

    @Test
    void unauthenticatedRequestCannotUsePhysicalBookManagement() {
        given().when().get("/livros/fisicos").then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "cliente", roles = "CLIENTE")
    void customerRoleCannotUsePhysicalBookManagement() {
        given().when().get("/livros/fisicos").then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "admin", roles = "ADMIN")
    void adminRoleCanUsePhysicalBookManagement() {
        when(fisicos.findAll()).thenReturn(List.of());
        given().when().get("/livros/fisicos").then().statusCode(200);
        verify(fisicos).findAll();
    }

    @Test
    void publicCatalogRemainsAvailableWithoutAuthentication() {
        when(catalogo.findAll()).thenReturn(List.of());
        given().when().get("/livros").then().statusCode(200);
        verify(catalogo).findAll();
    }
}
