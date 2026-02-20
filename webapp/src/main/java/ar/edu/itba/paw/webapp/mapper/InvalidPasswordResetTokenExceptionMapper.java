package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.InvalidPasswordResetTokenException;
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
public class InvalidPasswordResetTokenExceptionMapper implements ExceptionMapper<InvalidPasswordResetTokenException> {

    private static final Logger log = LoggerFactory.getLogger(InvalidPasswordResetTokenExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Context
    private HttpHeaders httpHeaders;

    @Override
    public Response toResponse(InvalidPasswordResetTokenException exception) {
        log.debug("Invalid password reset token: {}", exception.getMessage());

        Locale locale = ExceptionMapperHelper.getLocale(httpHeaders);
        String errorMessage = messageSource.getMessage(
                "exception.invalidPasswordResetToken",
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
