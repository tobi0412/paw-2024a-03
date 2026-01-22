package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.CategoryNotFoundException;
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
public class CategoryNotFoundExceptionMapper implements ExceptionMapper<CategoryNotFoundException> {
    private static final Logger LOGGER = LoggerFactory.getLogger(CategoryNotFoundExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Context
    private ContainerRequestContext requestContext;

    @Override
    public Response toResponse(CategoryNotFoundException exception) {
        LOGGER.warn("Category not found: {}", exception.getMessage());
        
        // Debug: log the Accept-Language header
        if (requestContext != null) {
            String acceptLanguage = requestContext.getHeaderString("Accept-Language");
            LOGGER.debug("Accept-Language header: {}", acceptLanguage);
        }
        
        Locale locale = ExceptionMapperHelper.getLocale(requestContext);
        LOGGER.debug("Using locale: {}", locale);
        
        String errorMessage = messageSource.getMessage(
            "exception.categoryNotFound", 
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

