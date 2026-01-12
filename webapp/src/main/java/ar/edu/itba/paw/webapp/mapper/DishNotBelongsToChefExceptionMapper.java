package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.DishNotBelongsToChefException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class DishNotBelongsToChefExceptionMapper implements ExceptionMapper<DishNotBelongsToChefException> {
    private static final Logger LOGGER = LoggerFactory.getLogger(DishNotBelongsToChefExceptionMapper.class);

    @Override
    public Response toResponse(DishNotBelongsToChefException exception) {
        LOGGER.warn("Dish does not belong to chef: {}", exception.getMessage());
        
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

