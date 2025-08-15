package ar.edu.itba.paw.webapp.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class JwtService {
    private static final long ACCESS_TOKEN_EXPIRATION = 1 * 60 * 60 * 1000; // 1 hora
    private static final long REFRESH_TOKEN_EXPIRATION = 7 * 24 * 60 * 60 * 1000; // 7 días

    private final SecretKey accessKey;
    private final SecretKey refreshKey;

    public JwtService() throws IOException {
        this.accessKey = loadKeyFromResource("access.key");
        this.refreshKey = loadKeyFromResource("refresh.key");
    }

    private SecretKey loadKeyFromResource(String fileName) throws IOException {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) {
                throw new IllegalStateException("No se encontró el archivo de clave: " + fileName);
            }
            byte[] keyBytes = is.readAllBytes();
            return Keys.hmacShaKeyFor(keyBytes);
        }
    }


    private Claims verifyToken(String token, SecretKey key) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Claims verifyAccessToken(String token) {
        return verifyToken(token, accessKey);
    }

    public Claims verifyRefreshToken(String token) {
        return verifyToken(token, refreshKey);
    }

    public String generateAccessToken(PawUserDetails userDetails) {
        return generateToken(userDetails, new Date(), ACCESS_TOKEN_EXPIRATION, accessKey);
    }

    public String generateRefreshToken(PawUserDetails userDetails) {
        return generateToken(userDetails, new Date(), REFRESH_TOKEN_EXPIRATION, refreshKey);
    }

    public String regenerateRefreshToken(PawUserDetails userDetails, Claims claims) {
        Date issuedAt = claims.getIssuedAt();
        
        return generateToken(userDetails, issuedAt, REFRESH_TOKEN_EXPIRATION, refreshKey);
    }

    private String generateToken(PawUserDetails userDetails, Date issuedAt, long expiration, SecretKey key) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));
        //TODO: PONER EL ID
//        claims.put("userId", userDetails. getUser().getId());

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(issuedAt)
                .setExpiration(new Date(issuedAt.getTime() + expiration))
                .signWith(key, SignatureAlgorithm.HS512)
                .compact();
    }
}