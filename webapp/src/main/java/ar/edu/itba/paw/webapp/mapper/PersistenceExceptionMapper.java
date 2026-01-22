package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;

import javax.persistence.PersistenceException;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Locale;

@Provider
public class PersistenceExceptionMapper implements ExceptionMapper<PersistenceException> {

    private static final Logger log = LoggerFactory.getLogger(PersistenceExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Context
    private ContainerRequestContext requestContext;

    @Override
    public Response toResponse(PersistenceException exception) {
        log.error("Persistence exception: {}", exception.getMessage(), exception);

        Locale locale = ExceptionMapperHelper.getLocale(requestContext);
        String errorMessage;
        
        // Intentar extraer un mensaje más específico si está disponible
        Throwable cause = exception.getCause();
        if (cause != null && cause.getMessage() != null) {
            String causeMessage = cause.getMessage();
            // Si es un error de constraint, intentar dar un mensaje más amigable
            if (causeMessage.contains("null") || causeMessage.contains("NOT NULL")) {
                errorMessage = messageSource.getMessage(
                    "exception.requiredFieldMissing", 
                    null, 
                    locale
                );
            } else if (causeMessage.contains("constraint") || causeMessage.contains("violation")) {
                errorMessage = messageSource.getMessage(
                    "exception.dataValidationFailed", 
                    null, 
                    locale
                );
            } else {
                errorMessage = messageSource.getMessage(
                    "exception.databaseError", 
                    null, 
                    locale
                );
            }
        } else {
            errorMessage = messageSource.getMessage(
                "exception.databaseError", 
                null, 
                locale
            );
        }

        ErrorDto errorDto = ErrorDto.withError(errorMessage);
        
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(errorDto)
                .build();
    }
}

