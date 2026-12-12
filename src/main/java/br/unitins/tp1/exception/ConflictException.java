package br.unitins.tp1.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

/** Application-level conflict response mapped to the API's Problem Details format. */
public class ConflictException extends WebApplicationException {

    public ConflictException(String message) {
        super(message, Response.status(Response.Status.CONFLICT).build());
    }

    public ConflictException(String message, Throwable cause) {
        super(message, cause, Response.status(Response.Status.CONFLICT).build());
    }
}
