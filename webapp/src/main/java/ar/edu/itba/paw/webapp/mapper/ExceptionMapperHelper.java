package ar.edu.itba.paw.webapp.mapper;

import org.springframework.context.i18n.LocaleContextHolder;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.HttpHeaders;
import java.util.List;
import java.util.Locale;

/**
 * Helper class for ExceptionMappers to consistently get the locale
 * from HttpHeaders or request context.
 */
public class ExceptionMapperHelper {

    /**
     * Gets the locale from HttpHeaders (most reliable method).
     * Falls back to English if no supported locale can be determined.
     * 
     * @param httpHeaders the JAX-RS HttpHeaders, may be null
     * @return a non-null Locale, defaults to English if no locale can be determined
     */
    public static Locale getLocale(HttpHeaders httpHeaders) {
        if (httpHeaders != null) {
            try {
                List<Locale> acceptableLanguages = httpHeaders.getAcceptableLanguages();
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
            } catch (Exception ignored) {
                // Fall through to default
            }
        }
        return Locale.ENGLISH;
    }

    /**
     * @deprecated Use {@link #getLocale(HttpHeaders)} instead for more reliable locale detection.
     */
    @Deprecated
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
     * Gets the locale from HttpServletRequest.
     * First tries LocaleContextHolder, then parses from Accept-Language header.
     * Falls back to English if no supported locale can be determined.
     * 
     * @param request the HttpServletRequest, may be null
     * @return a non-null Locale, defaults to English if no locale can be determined
     */
    public static Locale getLocale(HttpServletRequest request) {
        // First priority: try to get from LocaleContextHolder (set by LocaleFilter)
        Locale locale = LocaleContextHolder.getLocale();
        if (locale != null && !locale.equals(Locale.getDefault())) {
            return locale;
        }
        
        // Second priority: parse from Accept-Language header
        if (request != null) {
            String acceptLanguage = request.getHeader("Accept-Language");
            if (acceptLanguage != null && !acceptLanguage.trim().isEmpty()) {
                Locale parsedLocale = parseLocale(acceptLanguage);
                if (parsedLocale != null) {
                    return parsedLocale;
                }
            }
        }
        
        // Default fallback - always returns a non-null value
        return Locale.ENGLISH;
    }
    
    private static Locale parseLocale(String acceptLanguage) {
        if (acceptLanguage == null || acceptLanguage.trim().isEmpty()) {
            return null;
        }
        
        String[] languages = acceptLanguage.split(",");
        for (String lang : languages) {
            String language = lang.trim();
            
            if (language.contains(";")) {
                language = language.split(";")[0].trim();
            }
            
            if (language.contains("-")) {
                language = language.split("-")[0];
            }
            
            language = language.toLowerCase();
            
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

