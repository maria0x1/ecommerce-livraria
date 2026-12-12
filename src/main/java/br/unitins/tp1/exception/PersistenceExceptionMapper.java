package br.unitins.tp1.exception;

import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.hibernate.exception.ConstraintViolationException;

@Provider
public class PersistenceExceptionMapper implements ExceptionMapper<PersistenceException> {

    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(PersistenceExceptionMapper.class);

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(PersistenceException exception) {
        String sqlState = sqlState(exception);
        if ("23505".equals(sqlState) || "23503".equals(sqlState)) {
            LOG.warnf("Conflito de integridade em %s; sqlState=%s.", uriInfo.getRequestUri().getPath(), sqlState);
            return ProblemDetailsFactory.response(uriInfo, Response.Status.CONFLICT.getStatusCode(),
                    "Conflito", "O registro já existe ou conflita com outro registro.", null);
        }
        LOG.errorf("Falha de persistência não tratada em %s.", uriInfo.getRequestUri().getPath());
        return ProblemDetailsFactory.response(uriInfo, Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                "Erro interno", "Não foi possível concluir a operação.", null);
    }

    private String sqlState(Throwable throwable) {
        for (Throwable cause = throwable; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation) return violation.getSQLState();
        }
        return null;
    }
}
