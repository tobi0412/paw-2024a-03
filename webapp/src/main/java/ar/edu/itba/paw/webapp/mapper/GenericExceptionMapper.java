package ar.edu.itba.paw.webapp.mapper;

import ar.edu.itba.paw.webapp.dto.ErrorDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.Context;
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

    @Override
    public Response toResponse(Throwable exception) {
        // Only handle exceptions from API routes
        // For non-API routes, return 404 without body so SPA fallback servlet can handle them
        String path = uriInfo.getPath();
        if (path != null && !path.startsWith("api/")) {
            // For non-API routes, return 404 without body to let SPA fallback handle it
            if (exception instanceof NotFoundException) {
                return Response.status(Response.Status.NOT_FOUND).build();
            }
            // For other exceptions in non-API routes, log but return 404
            log.warn("Exception in non-API route {}: {}", path, exception.getMessage());
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        log.error("Unhandled exception in API route: {}", exception.getMessage(), exception);

        Locale locale = ExceptionMapperHelper.getLocale(requestContext);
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
}

