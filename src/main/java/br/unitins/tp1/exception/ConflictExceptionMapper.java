package br.unitins.tp1.exception;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ConflictExceptionMapper implements ExceptionMapper<ConflictException> {

    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(ConflictExceptionMapper.class);

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(ConflictException exception) {
        LOG.warnf("Conflito de negócio em %s.", uriInfo.getRequestUri().getPath());
        String detail = exception.getMessage();
        if (detail == null || detail.isBlank()) detail = "A operação conflita com o estado atual do recurso.";
        return ProblemDetailsFactory.response(uriInfo, Response.Status.CONFLICT.getStatusCode(),
                "Conflito", detail, null);
    }
}
