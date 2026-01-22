package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.webapp.dto.ErrorDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;

@Component
public class RestAccessDeniedHandler implements AccessDeniedHandler {

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, AccessDeniedException ex) throws IOException, ServletException {
        // Get locale from LocaleContextHolder or parse from Accept-Language header
        Locale locale = LocaleContextHolder.getLocale();
        if (locale == null || locale.equals(Locale.getDefault())) {
            locale = parseLocale(request.getHeader("Accept-Language"));
        }
        
        // Get internationalized error message
        String errorMessage = messageSource.getMessage(
            "auth.accessDenied",
            null,
            locale
        );
        
        // Build error response using ErrorDto
        ErrorDto errorDto = ErrorDto.withError(errorMessage);
        
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.getWriter().write(objectMapper.writeValueAsString(errorDto));
    }
    
    private Locale parseLocale(String acceptLanguage) {
        if (acceptLanguage == null || acceptLanguage.trim().isEmpty()) {
            return Locale.ENGLISH;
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
        return Locale.ENGLISH;
    }
}
