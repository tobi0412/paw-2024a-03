package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.interfaces.exceptions.ChefMaxDishesExceededException;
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
public class ChefMaxDishesExceededExceptionMapper implements ExceptionMapper<ChefMaxDishesExceededException> {
    private static final Logger LOGGER = LoggerFactory.getLogger(ChefMaxDishesExceededExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Context
    private HttpHeaders httpHeaders;

    @Override
    public Response toResponse(ChefMaxDishesExceededException exception) {
        LOGGER.warn("Chef max dishes exceeded: current={}, max={}", exception.getCurrentCount(), exception.getMaxAllowed());

        Locale locale = ExceptionMapperHelper.getLocale(httpHeaders);
        String errorMessage = messageSource.getMessage(
                "exception.chefMaxDishesExceeded",
                new Object[]{exception.getMaxAllowed()},
                locale
        );

        ErrorDto errorDto = ErrorDto.withError(errorMessage);

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(errorDto)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
