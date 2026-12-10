package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;

import org.junit.jupiter.api.Test;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.oidc.server.OidcWireMock;
import io.quarkus.test.oidc.server.OidcWiremockTestResource;
import io.quarkus.test.security.TestSecurity;

@QuarkusTest
@QuarkusTestResource(OidcWiremockTestResource.class)
class KeycloakSecurityTest {

    @OidcWireMock
    WireMockServer wireMockServer;

    @Test
    void administrativeEndpointRejectsAnonymousRequest() {
        given().when().get("/usuarios-admin").then().statusCode(401);
    }

    @Test
    void administrativeEndpointRejectsInvalidBearerToken() {
        wireMockServer.stubFor(WireMock.post(
                        "/auth/realms/quarkus/protocol/openid-connect/token/introspect")
                .withRequestBody(WireMock.matching(".*token=expired.*"))
                .willReturn(WireMock.aResponse().withStatus(400)));
        given().auth().oauth2("expired").when()
                .get("/usuarios-admin").then().statusCode(401);
    }

    @Test
    @TestSecurity(user = "cliente-teste", roles = "CLIENTE")
    void clientCannotAccessAdministrativeEndpoint() {
        given().when().get("/usuarios-admin").then().statusCode(403);
    }

    @Test
    @TestSecurity(user = "admin-teste", roles = "ADMIN")
    void adminCanAccessAdministrativeEndpoint() {
        given().when().get("/usuarios-admin").then().statusCode(200);
    }
}
