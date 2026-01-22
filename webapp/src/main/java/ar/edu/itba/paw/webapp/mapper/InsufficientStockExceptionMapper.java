package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.InsufficientStockException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Locale;

@Provider
public class InsufficientStockExceptionMapper implements ExceptionMapper<InsufficientStockException> {
    private static final Logger LOGGER = LoggerFactory.getLogger(InsufficientStockExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Context
    private ContainerRequestContext requestContext;

    @Override
    public Response toResponse(InsufficientStockException exception) {
        LOGGER.warn("Insufficient stock: {}", exception.getMessage());
        
        Locale locale = ExceptionMapperHelper.getLocale(requestContext);
        String errorMessage = messageSource.getMessage(
            "exception.insufficientStock", 
            new Object[]{exception.getAvailable(), exception.getRequested()}, 
            locale
        );
        
        String dishName = exception.getDishName() != null ? exception.getDishName() : null;
        ErrorDto errorDto = ErrorDto.withInsufficientStock(
            errorMessage, 
            dishName, 
            exception.getAvailable(), 
            exception.getRequested()
        );
        
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(errorDto)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}

