package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.UnauthorizedOperationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class UnauthorizedOperationExceptionMapper implements ExceptionMapper<UnauthorizedOperationException> {

    private static final Logger log = LoggerFactory.getLogger(UnauthorizedOperationExceptionMapper.class);

    @Override
    public Response toResponse(UnauthorizedOperationException exception) {
        log.debug("Unauthorized operation: {}", exception.getMessage());

        String errorMessage = exception.getMessage() != null && !exception.getMessage().isEmpty()
                ? exception.getMessage()
                : "Unauthorized operation";

        return Response.status(Response.Status.FORBIDDEN)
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

