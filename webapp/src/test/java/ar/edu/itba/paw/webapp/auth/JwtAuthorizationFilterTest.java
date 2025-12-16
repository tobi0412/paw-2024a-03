package ar.edu.itba.paw.webapp.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.lenient;

@RunWith(MockitoJUnitRunner.class)
public class JwtAuthorizationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private PawUserDetailsService userDetailService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthorizationFilter jwtAuthorizationFilter;

    private static final String VALID_ACCESS_TOKEN = "valid_access_token";
    private static final String VALID_REFRESH_TOKEN = "valid_refresh_token";
    private static final String INVALID_TOKEN = "invalid_token";
    private static final String USERNAME = "test@example.com";
    private static final int USER_ID = 1;

    @Before
    public void setUp() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void testDoFilterInternal_WithValidAccessToken_ShouldSetAuthentication() throws ServletException, IOException {
        // 1. Precondiciones
        when(request.getHeader("Authorization")).thenReturn("Bearer " + VALID_ACCESS_TOKEN);
        
        Claims accessClaims = createMockClaims(USERNAME, USER_ID);
        when(jwtService.verifyAccessToken(VALID_ACCESS_TOKEN)).thenReturn(accessClaims);
        
        PawUserDetails userDetails = createMockUserDetails(USERNAME, USER_ID);
        when(userDetailService.loadUserByUsername(USERNAME)).thenReturn(userDetails);
        
        String regeneratedRefreshToken = "regenerated_refresh_token";
        when(jwtService.regenerateRefreshToken(userDetails, accessClaims)).thenReturn(regeneratedRefreshToken);

        // 2. Ejercita la class under test
        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        // 3. Postcondiciones - assertions
        verify(jwtService).verifyAccessToken(VALID_ACCESS_TOKEN);
        verify(userDetailService).loadUserByUsername(USERNAME);
        verify(jwtService).regenerateRefreshToken(userDetails, accessClaims);
        verify(response).setHeader("refresh-token", regeneratedRefreshToken);
        verify(response).setHeader("x-user-id", String.valueOf(USER_ID));
        verify(response, never()).setHeader(eq("access-token"), anyString());
        verify(filterChain).doFilter(request, response);
        
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void testDoFilterInternal_WithExpiredAccessTokenButValidRefreshToken_ShouldRenewTokens() throws ServletException, IOException {
        // 1. Precondiciones
        when(request.getHeader("Authorization")).thenReturn("Bearer " + VALID_REFRESH_TOKEN);
        
        // Access token falla (expiró)
        when(jwtService.verifyAccessToken(VALID_REFRESH_TOKEN))
            .thenThrow(new JwtException("Token expired"));
        
        // Refresh token es válido
        Claims refreshClaims = createMockClaims(USERNAME, USER_ID);
        when(jwtService.verifyRefreshToken(VALID_REFRESH_TOKEN)).thenReturn(refreshClaims);
        
        PawUserDetails userDetails = createMockUserDetails(USERNAME, USER_ID);
        when(userDetailService.loadUserByUsername(USERNAME)).thenReturn(userDetails);
        
        String newAccessToken = "new_access_token";
        String newRefreshToken = "new_refresh_token";
        when(jwtService.generateAccessToken(userDetails)).thenReturn(newAccessToken);
        when(jwtService.generateRefreshToken(userDetails)).thenReturn(newRefreshToken);

        // 2. Ejercita la class under test
        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        // 3. Postcondiciones - assertions
        verify(jwtService).verifyAccessToken(VALID_REFRESH_TOKEN);
        verify(jwtService).verifyRefreshToken(VALID_REFRESH_TOKEN);
        verify(userDetailService).loadUserByUsername(USERNAME);
        verify(jwtService).generateAccessToken(userDetails);
        verify(jwtService).generateRefreshToken(userDetails);
        
        // CRÍTICO: Debe enviar ambos tokens nuevos en los headers
        verify(response).setHeader("access-token", newAccessToken);
        verify(response).setHeader("refresh-token", newRefreshToken);
        verify(response).setHeader("x-user-id", String.valueOf(USER_ID));
        verify(filterChain).doFilter(request, response);
        
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void testDoFilterInternal_WithInvalidToken_ShouldClearContext() throws ServletException, IOException {
        // 1. Precondiciones
        when(request.getHeader("Authorization")).thenReturn("Bearer " + INVALID_TOKEN);
        
        // Access token falla
        when(jwtService.verifyAccessToken(INVALID_TOKEN))
            .thenThrow(new JwtException("Invalid token"));
        
        // Refresh token también falla
        when(jwtService.verifyRefreshToken(INVALID_TOKEN))
            .thenThrow(new JwtException("Invalid token"));

        // 2. Ejercita la class under test
        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        // 3. Postcondiciones - assertions
        verify(jwtService).verifyAccessToken(INVALID_TOKEN);
        verify(jwtService).verifyRefreshToken(INVALID_TOKEN);
        verify(userDetailService, never()).loadUserByUsername(anyString());
        verify(response, never()).setHeader(eq("access-token"), anyString());
        verify(response, never()).setHeader(eq("refresh-token"), anyString());
        verify(filterChain).doFilter(request, response);
        
        // SecurityContext debe estar limpio
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    public void testDoFilterInternal_WithoutAuthorizationHeader_ShouldContinueFilterChain() throws ServletException, IOException {
        // 1. Precondiciones
        when(request.getHeader("Authorization")).thenReturn(null);

        // 2. Ejercita la class under test
        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        // 3. Postcondiciones - assertions
        verify(jwtService, never()).verifyAccessToken(anyString());
        verify(jwtService, never()).verifyRefreshToken(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    public void testDoFilterInternal_WithNonBearerAuthorization_ShouldContinueFilterChain() throws ServletException, IOException {
        // 1. Precondiciones
        when(request.getHeader("Authorization")).thenReturn("Basic dGVzdDp0ZXN0");

        // 2. Ejercita la class under test
        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        // 3. Postcondiciones - assertions
        verify(jwtService, never()).verifyAccessToken(anyString());
        verify(jwtService, never()).verifyRefreshToken(anyString());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    public void testDoFilterInternal_WithValidAccessToken_ShouldNotSendAccessTokenInResponse() throws ServletException, IOException {
        // 1. Precondiciones
        when(request.getHeader("Authorization")).thenReturn("Bearer " + VALID_ACCESS_TOKEN);
        
        Claims accessClaims = createMockClaims(USERNAME, USER_ID);
        when(jwtService.verifyAccessToken(VALID_ACCESS_TOKEN)).thenReturn(accessClaims);
        
        PawUserDetails userDetails = createMockUserDetails(USERNAME, USER_ID);
        when(userDetailService.loadUserByUsername(USERNAME)).thenReturn(userDetails);
        
        String regeneratedRefreshToken = "regenerated_refresh_token";
        when(jwtService.regenerateRefreshToken(userDetails, accessClaims)).thenReturn(regeneratedRefreshToken);

        // 2. Ejercita la class under test
        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        // 3. Postcondiciones - assertions
        // CRÍTICO: Cuando el access token es válido, NO debe enviar access-token en la respuesta
        verify(response, never()).setHeader(eq("access-token"), anyString());
        verify(response).setHeader("refresh-token", regeneratedRefreshToken);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    public void testDoFilterInternal_WithExpiredAccessToken_ShouldSendBothTokensInResponse() throws ServletException, IOException {
        // 1. Precondiciones
        when(request.getHeader("Authorization")).thenReturn("Bearer " + VALID_REFRESH_TOKEN);
        
        when(jwtService.verifyAccessToken(VALID_REFRESH_TOKEN))
            .thenThrow(new JwtException("Token expired"));
        
        Claims refreshClaims = createMockClaims(USERNAME, USER_ID);
        when(jwtService.verifyRefreshToken(VALID_REFRESH_TOKEN)).thenReturn(refreshClaims);
        
        PawUserDetails userDetails = createMockUserDetails(USERNAME, USER_ID);
        when(userDetailService.loadUserByUsername(USERNAME)).thenReturn(userDetails);
        
        String newAccessToken = "new_access_token";
        String newRefreshToken = "new_refresh_token";
        when(jwtService.generateAccessToken(userDetails)).thenReturn(newAccessToken);
        when(jwtService.generateRefreshToken(userDetails)).thenReturn(newRefreshToken);

        // 2. Ejercita la class under test
        jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

        // 3. Postcondiciones - assertions
        // CRÍTICO: Cuando se renueva, DEBE enviar ambos tokens
        verify(response).setHeader("access-token", newAccessToken);
        verify(response).setHeader("refresh-token", newRefreshToken);
        verify(response).setHeader("x-user-id", String.valueOf(USER_ID));
        verify(filterChain).doFilter(request, response);
    }

    // Helper methods
    private Claims createMockClaims(String username, int userId) {
        Claims claims = mock(Claims.class);
        lenient().when(claims.getSubject()).thenReturn(username);
        lenient().when(claims.getIssuedAt()).thenReturn(new Date());
        lenient().when(claims.get("userId")).thenReturn(userId);
        return claims;
    }

    private PawUserDetails createMockUserDetails(String username, int userId) {
        PawUserDetails userDetails = mock(PawUserDetails.class);
        lenient().when(userDetails.getUsername()).thenReturn(username);
        lenient().when(userDetails.getUserId()).thenReturn((long) userId);
        lenient().when(userDetails.getAuthorities()).thenReturn(new ArrayList<>());
        return userDetails;
    }
}

