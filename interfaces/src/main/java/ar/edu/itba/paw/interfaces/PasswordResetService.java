package ar.edu.itba.paw.interfaces;

import java.util.Locale;
import java.util.Optional;

public interface PasswordResetService {
    

    void requestPasswordReset(String email, Locale locale);

    void resetPassword(int userId, String token, String newPassword, String repeatPassword);

    Optional<TokenValidationResult> validateToken(String token);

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




