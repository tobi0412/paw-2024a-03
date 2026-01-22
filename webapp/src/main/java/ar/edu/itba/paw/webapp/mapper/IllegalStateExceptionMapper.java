package ar.edu.itba.paw.webapp.mapper;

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
public class IllegalStateExceptionMapper implements ExceptionMapper<IllegalStateException> {

    private static final Logger log = LoggerFactory.getLogger(IllegalStateExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Context
    private ContainerRequestContext requestContext;

    @Override
    public Response toResponse(IllegalStateException exception) {
        log.error("Illegal state exception: {}", exception.getMessage(), exception);

        Locale locale = ExceptionMapperHelper.getLocale(requestContext);
        
        // Debug logging
        if (requestContext != null) {
            String acceptLanguage = requestContext.getHeaderString("Accept-Language");
            log.debug("Accept-Language header: {}", acceptLanguage);
        }
        log.debug("Resolved locale: {} (language: {}, country: {})", locale, locale.getLanguage(), locale.getCountry());
        
        String errorMessage = messageSource.getMessage(
            "exception.illegalState", 
            null, 
            locale
        );
        
        log.debug("Retrieved error message: {}", errorMessage);

        ErrorDto errorDto = ErrorDto.withError(errorMessage);
        
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(errorDto)
                .build();
    }
}

