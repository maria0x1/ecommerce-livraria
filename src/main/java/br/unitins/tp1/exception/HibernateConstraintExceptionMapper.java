package br.unitins.tp1.exception;

import org.hibernate.exception.ConstraintViolationException;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class HibernateConstraintExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    private static final org.jboss.logging.Logger LOG = org.jboss.logging.Logger.getLogger(HibernateConstraintExceptionMapper.class);

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        String state = exception.getSQLState();
        if ("23505".equals(state) || "23503".equals(state)) {
            LOG.warnf("Conflito de integridade em %s; sqlState=%s.", uriInfo.getRequestUri().getPath(), state);
            return ProblemDetailsFactory.response(uriInfo, Response.Status.CONFLICT.getStatusCode(),
                    "Conflito", "O registro conflita com dados existentes ou dependências do sistema.", null);
        }
        LOG.errorf("Violação de integridade não tratada em %s.", uriInfo.getRequestUri().getPath());
        return ProblemDetailsFactory.response(uriInfo, Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                "Erro interno", "Não foi possível concluir a operação.", null);
    }
}
