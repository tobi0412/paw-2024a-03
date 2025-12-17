package ar.edu.itba.paw.interfaces;

import java.util.Locale;
import java.util.Optional;

/**
 * Service for handling password reset operations
 */
public interface PasswordResetService {
    
    /**
     * Requests a password reset for the given email
     * Always returns success to prevent email enumeration
     * @param email email address of the user
     * @param locale locale for email localization
     */
    void requestPasswordReset(String email, Locale locale);
    
    /**
     * Resets the password using a token
     * @param userId ID of the user
     * @param token password reset token
     * @param newPassword new password
     * @throws IllegalArgumentException if token is invalid or doesn't belong to user
     */
    void resetPassword(int userId, String token, String newPassword);
    
    /**
     * Validates a password reset token and returns user information
     * @param token password reset token
     * @return TokenValidationResult with user ID and validity, or empty if invalid
     */
    Optional<TokenValidationResult> validateToken(String token);
    
    /**
     * Result of token validation
     */
    class TokenValidationResult {
        private final int userId;
        private final boolean valid;
        
        public TokenValidationResult(int userId, boolean valid) {
            this.userId = userId;
            this.valid = valid;
        }
        
        public int getUserId() {
            return userId;
        }
        
        public boolean isValid() {
            return valid;
        }
    }
}




