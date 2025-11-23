package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.PasswordResetToken;
import ar.edu.itba.paw.models.User;

import java.util.Optional;

public interface PasswordResetTokenService {
    PasswordResetToken createToken(User user);
    Optional<PasswordResetToken> findByToken(String token);
    boolean isValidToken(String token);
    void deleteToken(String token);
    void deleteByUserId(int userId);
}
