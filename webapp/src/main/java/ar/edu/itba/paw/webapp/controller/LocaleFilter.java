package ar.edu.itba.paw.webapp.controller;

import org.springframework.context.i18n.LocaleContextHolder;

import javax.annotation.Priority;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * JAX-RS filter that reads the Accept-Language header from incoming requests
 * and sets the Spring LocaleContextHolder accordingly.
 * This unifies language handling across all API endpoints.
 */
@Provider
@Priority(Priorities.HEADER_DECORATOR)
public class LocaleFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Locale DEFAULT_LOCALE = new Locale("en");
    private static final Set<String> SUPPORTED_LANGUAGES = new HashSet<>(Arrays.asList("es", "en"));

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String acceptLanguage = requestContext.getHeaderString("Accept-Language");
        Locale locale = parseLocale(acceptLanguage);
        // Set locale with inheritable=true so it's available in child threads
        LocaleContextHolder.setLocale(locale, true);
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        // Clean up the locale context after the request is processed
        LocaleContextHolder.resetLocaleContext();
    }

    /**
     * Parses the Accept-Language header value to extract a Locale.
     * Supports formats like: "es", "en", "es-AR", "en-US", "es,en;q=0.9"
     * Only returns supported languages (es, en), falls back to default otherwise.
     * 
     * @param acceptLanguage the Accept-Language header value
     * @return the parsed Locale, or default locale if language is not supported
     */
    private Locale parseLocale(String acceptLanguage) {
        if (acceptLanguage == null || acceptLanguage.trim().isEmpty()) {
            return DEFAULT_LOCALE;
        }

        // Handle multiple languages with quality values (e.g., "es,en;q=0.9")
        // Try each language in order of preference until we find a supported one
        String[] languages = acceptLanguage.split(",");
        
        for (String lang : languages) {
            String language = lang.trim();
            
            // Remove quality value if present (e.g., "en;q=0.9" -> "en")
            if (language.contains(";")) {
                language = language.split(";")[0].trim();
            }

            // Handle language-region format (e.g., "es-AR", "en-US") - extract base language
            if (language.contains("-")) {
                language = language.split("-")[0];
            }

            language = language.toLowerCase();

            // Only return if it's a supported language
            if (SUPPORTED_LANGUAGES.contains(language)) {
                return new Locale(language);
            }
        }

        // No supported language found, return default
        return DEFAULT_LOCALE;
    }
}
