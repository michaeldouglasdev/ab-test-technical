package org.acme.account.exception;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import org.hibernate.exception.ConstraintViolationException;

import java.sql.SQLIntegrityConstraintViolationException;

@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        String message = "Resource already exists or constraint violation.";
        Throwable cause = exception.getCause();
        if (cause instanceof SQLIntegrityConstraintViolationException sqlEx) {
            String constraintInfo = sqlEx.getMessage();
            if (constraintInfo != null) {
                if (constraintInfo.contains("uk_customer_cpf")) {
                    message = "CPF already registered.";
                } else if (constraintInfo.contains("uk_customer_email")) {
                    message = "Email already registered.";
                } else if (constraintInfo.contains("Duplicate entry")) {
                    message = "A record with this value already exists.";
                }
            }
        }
        return Response
                .status(Response.Status.CONFLICT)
                .type(MediaType.APPLICATION_JSON_TYPE)
                .entity(new ErrorResponse(message))
                .build();
    }

    public static final class ErrorResponse {
        public final String message;

        public ErrorResponse(String message) {
            this.message = message;
        }
    }
}
