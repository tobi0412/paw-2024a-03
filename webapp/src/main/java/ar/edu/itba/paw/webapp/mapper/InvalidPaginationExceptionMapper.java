package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.InvalidPaginationException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;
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
public class InvalidPaginationExceptionMapper implements ExceptionMapper<InvalidPaginationException> {
    
    @Autowired
    private MessageSource messageSource;

    @Context
    private ContainerRequestContext requestContext;

    @Override
    public Response toResponse(InvalidPaginationException exception) {
        Locale locale = ExceptionMapperHelper.getLocale(requestContext);
        String errorMessage = messageSource.getMessage(
            "exception.invalidPagination", 
            null, 
            locale
        );
        
        ErrorDto errorDto = ErrorDto.withError(errorMessage);
        
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(errorDto)
                .build();
    }
}

