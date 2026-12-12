package br.unitins.tp1.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class UnexpectedExceptionMapper implements ExceptionMapper<Exception> {

    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(UnexpectedExceptionMapper.class);

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(Exception exception) {
        if (exception instanceof WebApplicationException webException) return webException.getResponse();
        LOG.errorf("Falha inesperada na API em %s; tipo=%s.",
                uriInfo.getRequestUri().getPath(), exception.getClass().getSimpleName());
        return ProblemDetailsFactory.response(uriInfo, Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                "Erro interno", "Não foi possível concluir a operação.", null);
    }
}
