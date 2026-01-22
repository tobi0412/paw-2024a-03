package ar.edu.itba.paw.webapp.mapper;

import org.springframework.context.i18n.LocaleContextHolder;

import javax.ws.rs.container.ContainerRequestContext;
import java.util.Locale;

/**
 * Helper class for ExceptionMappers to consistently get the locale
 * from LocaleContextHolder or request context.
 */
public class ExceptionMapperHelper {

    /**
     * Gets the locale from the Accept-Language header first (most reliable),
     * then falls back to LocaleContextHolder if available.
     * Falls back to English if neither is available.
     * 
     * @param requestContext the JAX-RS request context, may be null
     * @return a non-null Locale, defaults to English if no locale can be determined
     */
    public static Locale getLocale(ContainerRequestContext requestContext) {
        // First priority: parse from Accept-Language header (most reliable source)
        if (requestContext != null) {
            String acceptLanguage = requestContext.getHeaderString("Accept-Language");
            if (acceptLanguage != null && !acceptLanguage.trim().isEmpty()) {
                Locale locale = parseLocale(acceptLanguage);
                if (locale != null) {
                    return locale;
                }
            }
        }
        
        // Second priority: try to get from LocaleContextHolder (set by LocaleFilter)
        // But only if it's not the default system locale
        Locale locale = LocaleContextHolder.getLocale();
        if (locale != null && !locale.equals(Locale.getDefault())) {
            return locale;
        }
        
        // Default fallback - always returns a non-null value
        return Locale.ENGLISH;
    }
    
    /**
     * Parses the Accept-Language header to extract a supported locale.
     * 
     * @param acceptLanguage the Accept-Language header value, may be null
     * @return a Locale if a supported language is found, null otherwise
     */
    private static Locale parseLocale(String acceptLanguage) {
        if (acceptLanguage == null || acceptLanguage.trim().isEmpty()) {
            return null;
        }
        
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
            
            // Create Locale objects directly for better compatibility with MessageSource
            // Note: Using deprecated constructor for compatibility with Spring MessageSource
            if ("es".equals(language)) {
                return new Locale("es");
            }
            if ("en".equals(language)) {
                return new Locale("en");
            }
        }
        
        return null;
    }
}

