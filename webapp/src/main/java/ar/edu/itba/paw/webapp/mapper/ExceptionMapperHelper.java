package ar.edu.itba.paw.webapp.mapper;

import org.springframework.context.i18n.LocaleContextHolder;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.core.HttpHeaders;
import java.util.List;
import java.util.Locale;


public class ExceptionMapperHelper {

    public static Locale getLocale(HttpHeaders httpHeaders) {
        if (httpHeaders != null) {
            try {
                String acceptLanguage = httpHeaders.getHeaderString("Accept-Language");
                if (acceptLanguage != null && !acceptLanguage.trim().isEmpty()) {
                    Locale parsedLocale = parseLocale(acceptLanguage);
                    if (parsedLocale != null) {
                        return parsedLocale;
                    }
                }
                
                List<Locale> acceptableLanguages = httpHeaders.getAcceptableLanguages();
                if (acceptableLanguages != null && !acceptableLanguages.isEmpty()) {
                    for (Locale loc : acceptableLanguages) {
                        String lang = loc.getLanguage().toLowerCase();
                        if ("es".equals(lang)) {
                            return Locale.forLanguageTag("es");
                        }
                        if ("en".equals(lang)) {
                            return Locale.forLanguageTag("en");
                        }
                    }
                }
            } catch (Exception e) {
                // Log y continuar con siguiente opción
                org.slf4j.LoggerFactory.getLogger(ExceptionMapperHelper.class)
                    .debug("Error parsing Accept-Language header: {}", e.getMessage());
            }
        }
        
        Locale localeFromContext = LocaleContextHolder.getLocale();
        if (localeFromContext != null) {
            return localeFromContext;
        }
        
        return Locale.getDefault();
    }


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

        Locale locale = LocaleContextHolder.getLocale();
        if (locale != null && !locale.equals(Locale.getDefault())) {
            return locale;
        }
        
        return Locale.ENGLISH;
    }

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
                return Locale.forLanguageTag("es");
            }
            if ("en".equals(language)) {
                return Locale.forLanguageTag("en");
            }
        }
        
        return null;
    }
}



