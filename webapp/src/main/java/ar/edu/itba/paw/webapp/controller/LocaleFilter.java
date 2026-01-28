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


@Provider
@Priority(Priorities.HEADER_DECORATOR)
public class LocaleFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Locale DEFAULT_LOCALE = new Locale("en");
    private static final Set<String> SUPPORTED_LANGUAGES = new HashSet<>(Arrays.asList("es", "en"));

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String acceptLanguage = requestContext.getHeaderString("Accept-Language");
        Locale locale = parseLocale(acceptLanguage);
        LocaleContextHolder.setLocale(locale, true);
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        LocaleContextHolder.resetLocaleContext();
    }

    private Locale parseLocale(String acceptLanguage) {
        if (acceptLanguage == null || acceptLanguage.trim().isEmpty()) {
            return DEFAULT_LOCALE;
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

            if (SUPPORTED_LANGUAGES.contains(language)) {
                return new Locale(language);
            }
        }

        return DEFAULT_LOCALE;
    }
}
