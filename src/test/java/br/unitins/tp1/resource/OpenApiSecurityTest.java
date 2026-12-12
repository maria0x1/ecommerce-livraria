package br.unitins.tp1.resource;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.oidc.server.OidcWiremockTestResource;
import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;

@QuarkusTest
@QuarkusTestResource(OidcWiremockTestResource.class)
class OpenApiSecurityTest {

    @Test
    void documentsJwtBearerAndRoleRequirements() {
        String document = RestAssured.given()
                .accept("application/json")
                .when()
                .get("/q/openapi?format=json")
                .then()
                .statusCode(200)
                .extract()
                .asString();

        JsonPath openApi = new JsonPath(document);
        Map<String, Object> bearerAuth = openApi.getMap("components.securitySchemes.BearerAuth");
        assertThat(bearerAuth, is(notNullValue()));
        assertThat(bearerAuth.get("type"), is("http"));
        assertThat(bearerAuth.get("scheme"), is("bearer"));
        assertThat(bearerAuth.get("bearerFormat"), is("JWT"));

        List<String> adminRequirement = openApi.getList("paths['/usuarios-admin'].get.security[0].BearerAuth");
        List<String> clienteRequirement = openApi.getList("paths['/clientes/me'].get.security[0].BearerAuth");
        assertThat(adminRequirement, is(empty()));
        assertThat(clienteRequirement, is(empty()));
        assertThat(openApi.getList("paths['/usuarios-admin'].get['x-required-roles']"), is(List.of("ADMIN")));
        assertThat(openApi.getList("paths['/clientes/me'].get['x-required-roles']"), is(List.of("CLIENTE")));

        List<Map<String, Object>> tags = openApi.getList("tags");
        assertTrue(tags.stream().anyMatch(tag -> "Usuários administrativos".equals(tag.get("name"))
                && tag.get("description").toString().contains("ADMIN")));
        assertTrue(tags.stream().anyMatch(tag -> "Clientes".equals(tag.get("name"))
                && tag.get("description").toString().contains("CLIENTE")));
    }
}
