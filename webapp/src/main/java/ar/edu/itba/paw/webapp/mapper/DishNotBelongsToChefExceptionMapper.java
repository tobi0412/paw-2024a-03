package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.DishNotBelongsToChefException;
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
public class DishNotBelongsToChefExceptionMapper implements ExceptionMapper<DishNotBelongsToChefException> {
    private static final Logger LOGGER = LoggerFactory.getLogger(DishNotBelongsToChefExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Context
    private ContainerRequestContext requestContext;

    @Override
    public Response toResponse(DishNotBelongsToChefException exception) {
        LOGGER.warn("Dish does not belong to chef: {}", exception.getMessage());
        
        Locale locale = ExceptionMapperHelper.getLocale(requestContext);
        String errorMessage = messageSource.getMessage(
            "exception.dishNotBelongsToChef", 
            null, 
            locale
        );
        
        ErrorDto errorDto = ErrorDto.withError(errorMessage);
        
        return Response.status(Response.Status.BAD_REQUEST)
                .entity(errorDto)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}

