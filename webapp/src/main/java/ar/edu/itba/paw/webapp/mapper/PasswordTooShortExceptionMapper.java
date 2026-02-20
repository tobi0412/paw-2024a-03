package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.PasswordTooShortException;
import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;

import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Locale;

@Provider
public class PasswordTooShortExceptionMapper implements ExceptionMapper<PasswordTooShortException> {

    private static final Logger log = LoggerFactory.getLogger(PasswordTooShortExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Context
    private HttpHeaders httpHeaders;

    @Override
    public Response toResponse(PasswordTooShortException exception) {
        log.debug("Password too short: {}", exception.getMessage());

        Locale locale = ExceptionMapperHelper.getLocale(httpHeaders);
        String errorMessage = messageSource.getMessage(
                "exception.passwordTooShort",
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
