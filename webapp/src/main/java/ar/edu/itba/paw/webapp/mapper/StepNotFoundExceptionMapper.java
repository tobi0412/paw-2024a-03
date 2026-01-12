package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.StepNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class StepNotFoundExceptionMapper implements ExceptionMapper<StepNotFoundException> {
    private static final Logger LOGGER = LoggerFactory.getLogger(StepNotFoundExceptionMapper.class);

    @Override
    public Response toResponse(StepNotFoundException exception) {
        LOGGER.warn("Step not found: {}", exception.getMessage());
        
        String errorJson = String.format("{\"error\": \"%s\"}", 
            escapeJson(exception.getMessage()));
        
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(errorJson)
                .type(MediaType.APPLICATION_JSON)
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

