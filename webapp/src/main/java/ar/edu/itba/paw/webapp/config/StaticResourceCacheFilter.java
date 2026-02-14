package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.utils.CacheUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.regex.Pattern;

@Component("staticResourceCacheFilter")
@Order(2)
public class StaticResourceCacheFilter implements Filter {

    private static final Pattern HASHED_FILE_PATTERN = Pattern.compile(
        ".*\\.[a-f0-9]{16,}\\.[a-z]{2,4}$",
        Pattern.CASE_INSENSITIVE
    );

    private static final int CACHE_MAX_AGE = 31536000; // 365 días

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        if (!"GET".equalsIgnoreCase(httpRequest.getMethod())) {
            chain.doFilter(request, response);
            return;
        }
        
        String requestURI = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        
        if (requestURI != null && requestURI.startsWith(contextPath + "/app/")) {
            String fileName = requestURI.substring(requestURI.lastIndexOf('/') + 1);
            
            if (fileName != null && HASHED_FILE_PATTERN.matcher(fileName).matches()) {
                httpResponse.setHeader("Cache-Control",
                    CacheUtils.createCacheControlHeader(CACHE_MAX_AGE, false));
                long expiresTime = (System.currentTimeMillis() / 1000) + CACHE_MAX_AGE;
                httpResponse.setDateHeader("Expires", expiresTime * 1000);
            }
        }
        
        chain.doFilter(request, response);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void destroy() {
    }
}

