package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.PasswordResetToken;
import ar.edu.itba.paw.models.User;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PasswordResetTokenDao {
    PasswordResetToken create(User user, String token, LocalDateTime expiryDate);
    Optional<PasswordResetToken> findByToken(String token);
    void delete(PasswordResetToken token);
    void deleteByUserId(int userId);
}
