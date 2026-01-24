package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.webapp.dto.ErrorDto;
import ar.edu.itba.paw.webapp.mapper.ExceptionMapperHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Base64;
import java.util.Locale;

@Component
@Order(1)
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final PawUserDetailsService userDetailService;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private ObjectMapper objectMapper;

    public JwtAuthenticationFilter(JwtService jwtService, 
                                 AuthenticationManager authenticationManager,
                                 PawUserDetailsService userDetailService) {
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailService = userDetailService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Basic ")) {
            try {
                handleBasicAuth(authHeader, request, response);
            } catch (Exception e) {
                SecurityContextHolder.clearContext();
                // Retornar 401 cuando las credenciales Basic Auth son inválidas
                handleInvalidCredentials(request, response);
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private void handleBasicAuth(String authHeader, HttpServletRequest request, HttpServletResponse response) {
        String base64Credentials = authHeader.substring(6);
        String credentials = new String(Base64.getDecoder().decode(base64Credentials));
        String[] values = credentials.split(":", 2);

        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(values[0], values[1])
        );

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BadCredentialsException("Invalid credentials");
        }

        PawUserDetails userDetails = (PawUserDetails) userDetailService.loadUserByUsername(values[0]);
        
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        SecurityContextHolder.getContext().setAuthentication(authentication);
        response.addHeader("access-token", accessToken);
        response.addHeader("refresh-token", refreshToken);
        response.addHeader("x-user-id", String.valueOf(userDetails.getUserId()));
    }

    private void handleInvalidCredentials(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Get locale using the common helper
        Locale locale = ExceptionMapperHelper.getLocale(request);
        
        // Get internationalized error message
        String errorMessage = messageSource.getMessage(
            "auth.invalidCredentials",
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
}