package ar.edu.itba.paw.webapp.mapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.persistence.PersistenceException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class PersistenceExceptionMapper implements ExceptionMapper<PersistenceException> {

    private static final Logger log = LoggerFactory.getLogger(PersistenceExceptionMapper.class);

    @Override
    public Response toResponse(PersistenceException exception) {
        log.error("Persistence exception: {}", exception.getMessage(), exception);

        String errorMessage = "Database error occurred";
        
        // Intentar extraer un mensaje más específico si está disponible
        Throwable cause = exception.getCause();
        if (cause != null && cause.getMessage() != null) {
            String causeMessage = cause.getMessage();
            // Si es un error de constraint, intentar dar un mensaje más amigable
            if (causeMessage.contains("null") || causeMessage.contains("NOT NULL")) {
                errorMessage = "Required field is missing";
            } else if (causeMessage.contains("constraint") || causeMessage.contains("violation")) {
                errorMessage = "Data validation failed";
            } else {
                errorMessage = causeMessage;
            }
        }

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity("{\"error\": \"" + escapeJson(errorMessage) + "\"}")
                .build();
    }

    private String escapeJson(String str) {
        if (str == null) {
            return "";
        }
        return str.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}

