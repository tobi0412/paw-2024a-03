package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.InsufficientStockException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

@Provider
public class InsufficientStockExceptionMapper implements ExceptionMapper<InsufficientStockException> {
    private static final Logger LOGGER = LoggerFactory.getLogger(InsufficientStockExceptionMapper.class);

    @Override
    public Response toResponse(InsufficientStockException exception) {
        LOGGER.warn("Insufficient stock: {}", exception.getMessage());
        
        String dishName = exception.getDishName() != null ? escapeJson(exception.getDishName()) : "el plato";
        String errorJson = String.format(
            "{\"error\": \"%s\", \"dishName\": \"%s\", \"available\": %d, \"requested\": %d}",
            escapeJson(exception.getMessage()),
            dishName,
            exception.getAvailable(),
            exception.getRequested()
        );
        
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

