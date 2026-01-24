package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;

import javax.validation.ConstraintViolationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Locale;
import java.util.stream.Collectors;

@Provider
public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    private static final Logger log = LoggerFactory.getLogger(ConstraintViolationExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Context
    private HttpHeaders httpHeaders;

    @Override
    public Response toResponse(ConstraintViolationException exception) {

        Locale locale = ExceptionMapperHelper.getLocale(httpHeaders);
        
        log.debug("Processing {} constraint violations for locale: {}", 
                  exception.getConstraintViolations().size(), locale);
        
        String errorMessage = exception.getConstraintViolations().stream()
                .map(violation -> {
                    String message = violation.getMessage();
                    
                    // Si el mensaje viene como clave sin traducir (formato {key}), traducirlo
                    // Esto puede pasar si Bean Validation no tradujo el mensaje por alguna razón
                    if (message != null && message.startsWith("{") && message.endsWith("}")) {
                        String key = message.substring(1, message.length() - 1);
                        try {
                            String translated = messageSource.getMessage(key, null, locale);
                            log.debug("Translated key '{}' to '{}' for locale {}", key, translated, locale);
                            return translated;
                        } catch (Exception e) {
                            log.warn("Could not translate message key '{}' for locale {}: {}", 
                                    key, locale, e.getMessage());
                            // Si no se puede traducir, usar la clave como fallback
                            return message;
                        }
                    }
                    
                    // El mensaje ya debería estar traducido por Bean Validation
                    // Si viene como string literal, usarlo tal cual (puede ser un mensaje personalizado)
                    return message != null ? message : "Validation error";
                })
                .collect(Collectors.joining(", "));

        // Si no hay mensajes específicos, usar un mensaje genérico internacionalizado
        if (errorMessage.isEmpty()) {
            errorMessage = messageSource.getMessage(
                "exception.validationFailed", 
                null, 
                locale
            );
        }

        ErrorDto errorDto = ErrorDto.withError(errorMessage);
        
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(errorDto)
                .build();
    }
}

