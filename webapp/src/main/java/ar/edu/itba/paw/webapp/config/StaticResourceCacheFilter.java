package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Filter que configura cache no condicional para recursos estáticos con cache busting.
 * Los archivos con hash en el nombre (ej: main.abc123.js) pueden usar cache no condicional
 * porque el nombre único ya garantiza la versión correcta.
 */
@Component("staticResourceCacheFilter")
@Order(2)
public class StaticResourceCacheFilter implements Filter {

    // Patrón para detectar archivos con hash: nombre.hash.ext
    // Ejemplos: main.def44e5c23144e2091e1.js, vendors.25d462d8260d08496da0.js
    // También imágenes: images/logo.abc123.png
    private static final Pattern HASHED_FILE_PATTERN = Pattern.compile(
        ".*\\.[a-f0-9]{16,}\\.[a-z]{2,4}$", // hash de al menos 16 caracteres hex seguido de extensión
        Pattern.CASE_INSENSITIVE
    );

    // Cache por 1 año para recursos estáticos con hash (son inmutables)
    private static final int CACHE_MAX_AGE = 31536000; // 365 días

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        // Solo procesar requests GET
        if (!"GET".equalsIgnoreCase(httpRequest.getMethod())) {
            chain.doFilter(request, response);
            return;
        }
        
        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        
        // Solo aplicar a recursos estáticos en /app/* que tengan hash en el nombre
        if (requestURI != null && requestURI.startsWith(contextPath + "/app/")) {
            String fileName = requestURI.substring(requestURI.lastIndexOf('/') + 1);
            
            // Verificar si el archivo tiene hash en el nombre
            if (fileName != null && HASHED_FILE_PATTERN.matcher(fileName).matches()) {
                // Configurar cache no condicional (public porque son recursos estáticos)
                httpResponse.setHeader("Cache-Control", 
                    CacheUtils.createCacheControlHeader(CACHE_MAX_AGE, false));
                // Expires header (opcional, pero ayuda con compatibilidad)
                long expiresTime = (System.currentTimeMillis() / 1000) + CACHE_MAX_AGE;
                httpResponse.setDateHeader("Expires", expiresTime * 1000);
            }
        }
        
        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialization needed
    }

    @Override
    public void destroy() {
        // No cleanup needed
    }
}

