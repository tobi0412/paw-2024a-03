package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.webapp.dto.ErrorDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Locale;

@Component("restAuthenticationEntryPoint")
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authenticationException) throws IOException, ServletException {
        // Only add CORS headers if this is a cross-origin request (Origin header present)
        // Same-origin requests don't need CORS headers, reducing overhead
        String origin = request.getHeader("Origin");
        if (origin != null) {
            // Check if origin is allowed
            if (origin.equals("http://pawserver.it.itba.edu.ar") ||
                origin.equals("https://pawserver.it.itba.edu.ar")) {
                response.setHeader("Access-Control-Allow-Origin", origin);
                response.setHeader("Access-Control-Allow-Credentials", "true");
                response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, HEAD");
                response.setHeader("Access-Control-Max-Age", "3600");
                response.setHeader("Access-Control-Allow-Headers", "Authorization, Content-Type, Accept, Origin");
                response.setHeader("Access-Control-Expose-Headers", "access-token, refresh-token, x-user-id, link");
            }
        }
        
        // Get locale from LocaleContextHolder or parse from Accept-Language header
        Locale locale = LocaleContextHolder.getLocale();
        if (locale == null || locale.equals(Locale.getDefault())) {
            locale = parseLocale(request.getHeader("Accept-Language"));
        }
        
        // Get internationalized error message
        String errorMessage = messageSource.getMessage(
            "auth.authenticationRequired",
            null,
            locale
        );
        
        // Build error response using ErrorDto
        ErrorDto errorDto = ErrorDto.withError(errorMessage);
        
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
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
