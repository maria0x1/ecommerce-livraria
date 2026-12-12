package br.unitins.tp1.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URI;

import org.junit.jupiter.api.Test;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

class ExceptionMappingTest {

    private UriInfo uri() {
        UriInfo uri = mock(UriInfo.class);
        when(uri.getRequestUri()).thenReturn(URI.create("https://api.example.test/recurso/3"));
        return uri;
    }

    @Test
    void conflictMapsTo409() {
        ConflictExceptionMapper mapper = new ConflictExceptionMapper();
        mapper.uriInfo = uri();
        assertEquals(409, mapper.toResponse(new ConflictException("Registro já existe.")).getStatus());
    }

    @Test
    void unexpectedFailureReturnsGeneric500WithoutSensitiveExceptionText() {
        UnexpectedExceptionMapper mapper = new UnexpectedExceptionMapper();
        mapper.uriInfo = uri();
        Response response = mapper.toResponse(new IllegalStateException("secret-token-and-password"));
        assertEquals(500, response.getStatus());
        ProblemDetails problem = (ProblemDetails) response.getEntity();
        assertEquals("Não foi possível concluir a operação.", problem.detail());
        assertFalse(problem.toString().contains("secret-token-and-password"));
    }
}
