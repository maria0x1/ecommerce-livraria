package br.unitins.tp1.exception;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class BadRequestExceptionMapper implements ExceptionMapper<BadRequestException> {

    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(BadRequestExceptionMapper.class);

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(BadRequestException exception) {
        LOG.warnf("Requisição inválida em %s.", uriInfo.getRequestUri().getPath());
        String detail = exception.getMessage();
        if (detail == null || detail.isBlank()) {
            detail = "A requisição não pôde ser processada.";
        }

        return ProblemDetailsFactory.response(
                uriInfo,
                Response.Status.BAD_REQUEST.getStatusCode(),
                "Requisição inválida",
                detail,
                null);
    }
}
