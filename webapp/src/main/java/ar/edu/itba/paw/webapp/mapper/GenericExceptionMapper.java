package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.HttpHeaders;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.Locale;

/**
 * Generic exception mapper for unhandled exceptions.
 * This mapper catches any exception that doesn't have a specific mapper.
 * It should have the lowest priority to allow specific mappers to handle their exceptions first.
 * 
 * IMPORTANT: This mapper only handles exceptions from API routes (/api/*).
 * For non-API routes, NotFoundException is returned as 404 without body to allow SPA fallback servlet to handle them.
 */
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger log = LoggerFactory.getLogger(GenericExceptionMapper.class);

    @Autowired
    private MessageSource messageSource;

    @Context
    private UriInfo uriInfo;

    @Context
    private ContainerRequestContext requestContext;

    @Context
    private HttpHeaders httpHeaders;

    @Override
    public Response toResponse(Throwable exception) {
        String path = uriInfo.getPath();
        Locale locale = getLocaleFromHeaders();
        
        // For non-API routes, return 404 without body to let SPA fallback handle it
        if (path != null && !path.startsWith("api/")) {
            if (exception instanceof NotFoundException) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            log.warn("Exception in non-API route {}: {}", path, exception.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Handle JAX-RS NotFoundException (endpoint doesn't exist)
        if (exception instanceof NotFoundException) {
            log.warn("API endpoint not found: {}", path);
            String errorMessage = messageSource.getMessage(
                "exception.endpointNotFound", 
                null, 
                locale
            );
            return Response.status(Response.Status.NOT_FOUND)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(ErrorDto.withError(errorMessage))
                    .build();
        }

        // Handle JAX-RS BadRequestException (missing/invalid parameters, headers, etc.)
        if (exception instanceof BadRequestException) {
            log.warn("Bad request to API endpoint {}: {}", path, exception.getMessage());
            String errorMessage = messageSource.getMessage(
                "exception.badRequest", 
                null, 
                locale
            );
            return Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(ErrorDto.withError(errorMessage))
                    .build();
        }

        // Handle other WebApplicationExceptions (preserve their status code)
        if (exception instanceof WebApplicationException) {
            WebApplicationException webEx = (WebApplicationException) exception;
            Response.Status status = Response.Status.fromStatusCode(webEx.getResponse().getStatus());
            log.warn("WebApplicationException in API route {}: {} (status: {})", 
                    path, exception.getMessage(), status);
            
            String messageKey = getMessageKeyForStatus(status);
            String errorMessage = messageSource.getMessage(messageKey, null, locale);
            
            return Response.status(status)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(ErrorDto.withError(errorMessage))
                    .build();
        }

        // For all other unhandled exceptions, return 500
        log.error("Unhandled exception in API route: {}", exception.getMessage(), exception);

        String errorMessage = messageSource.getMessage(
            "exception.internalServerError", 
            null, 
            locale
        );

        ErrorDto errorDto = ErrorDto.withError(errorMessage);
        
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(errorDto)
                .build();
    }

    /**
     * Maps HTTP status codes to appropriate message keys.
     */
    private String getMessageKeyForStatus(Response.Status status) {
        if (status == null) {
            return "exception.internalServerError";
        }
        switch (status) {
            case NOT_FOUND:
                return "exception.endpointNotFound";
            case BAD_REQUEST:
                return "exception.badRequest";
            case UNAUTHORIZED:
                return "auth.authenticationRequired";
            case FORBIDDEN:
                return "auth.accessDenied";
            case METHOD_NOT_ALLOWED:
                return "exception.methodNotAllowed";
            case UNSUPPORTED_MEDIA_TYPE:
                return "exception.unsupportedMediaType";
            default:
                return "exception.internalServerError";
        }
    }

    /**
     * Gets the locale from HttpHeaders (more reliable for early exceptions like MethodNotAllowed).
     * Falls back to ContainerRequestContext if HttpHeaders is not available.
     */
    private Locale getLocaleFromHeaders() {
        // First try HttpHeaders.getAcceptableLanguages() which is more reliable
        if (httpHeaders != null) {
            try {
                java.util.List<Locale> acceptableLanguages = httpHeaders.getAcceptableLanguages();
                if (acceptableLanguages != null && !acceptableLanguages.isEmpty()) {
                    for (Locale loc : acceptableLanguages) {
                        String lang = loc.getLanguage().toLowerCase();
                        if ("es".equals(lang)) {
                            return new Locale("es");
                        }
                        if ("en".equals(lang)) {
                            return new Locale("en");
                        }
                    }
                }
            } catch (Exception e) {
                log.debug("Could not get locale from HttpHeaders: {}", e.getMessage());
            }
        }
        
        // Fallback to ExceptionMapperHelper (uses ContainerRequestContext)
        return ExceptionMapperHelper.getLocale(requestContext);
    }
}

