package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.EmailAlreadyTakenException;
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
public class EmailAlreadyTakenExceptionMapper implements ExceptionMapper<EmailAlreadyTakenException> {
    private static final Logger LOGGER = LoggerFactory.getLogger(EmailAlreadyTakenExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Context
    private ContainerRequestContext requestContext;

    @Override
    public Response toResponse(EmailAlreadyTakenException exception) {
        LOGGER.warn("Email already taken: {}", exception.getEmail());
        
        Locale locale = ExceptionMapperHelper.getLocale(requestContext);
        String errorMessage = messageSource.getMessage(
            "exception.emailAlreadyTaken", 
            null, 
            locale
        );
        
        ErrorDto errorDto = ErrorDto.withError(errorMessage);
        
        return Response.status(Response.Status.CONFLICT)
                .entity(errorDto)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}

