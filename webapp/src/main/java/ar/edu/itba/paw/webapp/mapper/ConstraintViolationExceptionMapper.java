package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;

import javax.validation.ConstraintViolation;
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
                    
                    if (message == null || message.isEmpty()) {
                        return message;
                    }
                    
                    // Si el mensaje viene como clave (formato {key}), extraer la clave y traducir
                    if (message.startsWith("{") && message.endsWith("}")) {
                        String key = message.substring(1, message.length() - 1);
                        try {
                            String translated = messageSource.getMessage(key, null, locale);
                            log.debug("Translated key '{}' to '{}' for locale {}", key, translated, locale);
                            return translated;
                        } catch (Exception e) {
                            log.warn("Could not translate message key '{}' for locale {}: {}", key, locale, e.getMessage());
                            return message;
                        }
                    }
                    
                    // Si el mensaje ya viene traducido pero está en inglés y el locale es español,
                    // intentar traducirlo. Esto puede pasar si Hibernate Validator tradujo algunos
                    // mensajes pero otros no debido a problemas con el ResourceBundleLocator
                    if (locale.getLanguage().equals("es") && 
                        message.matches("^[A-Z].*") && 
                        !message.startsWith("El ") && 
                        !message.startsWith("La ")) {
                        
                        // El mensaje parece estar en inglés, intentar encontrar la clave correspondiente
                        // Mapeo de mensajes en inglés a claves de validación
                        String key = null;
                        if (message.contains("Stock") && message.contains("negative")) {
                            key = "validation.dish.stock.min";
                        } else if (message.contains("Price") && message.contains("positive")) {
                            key = "validation.dish.price.positive";
                        } else if (message.contains("Name") && message.contains("required")) {
                            key = "validation.dish.name.required";
                        } else if (message.contains("Category") && message.contains("positive")) {
                            key = "validation.dish.category.positive";
                        } else if (message.contains("Category") && message.contains("required")) {
                            key = "validation.dish.category.required";
                        } else if (message.contains("Description") && message.contains("required")) {
                            key = "validation.dish.description.required";
                        } else if (message.contains("Step") && message.contains("between")) {
                            key = "validation.dish.step.range";
                        } else if (message.contains("Step") && message.contains("required")) {
                            key = "validation.dish.step.required";
                        } else if (message.contains("Stock") && message.contains("required")) {
                            key = "validation.dish.stock.required";
                        } else if (message.contains("Price") && message.contains("required")) {
                            key = "validation.dish.price.required";
                        } else if (message.contains("Chef") && message.contains("required")) {
                            key = "validation.dish.chef.required";
                        } else if (message.contains("Available") && message.contains("required")) {
                            key = "validation.dish.available.required";
                        }
                        
                        if (key != null) {
                            try {
                                String translated = messageSource.getMessage(key, null, locale);
                                log.debug("Translated English message '{}' using key '{}' to '{}'", 
                                         message, key, translated);
                                return translated;
                            } catch (Exception e) {
                                log.debug("Could not translate using key '{}': {}", key, e.getMessage());
                            }
                        }
                    }
                    
                    return message;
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

