package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.interfaces.PasswordResetTokenService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.PasswordResetToken;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserService userService;
    private final PasswordResetTokenService passwordResetTokenService;
    private final EmailService emailService;

    @Autowired
    public PasswordResetServiceImpl(UserService userService, 
                                    PasswordResetTokenService passwordResetTokenService,
                                    EmailService emailService) {
        this.userService = userService;
        this.passwordResetTokenService = passwordResetTokenService;
        this.emailService = emailService;
    }

    @Override
    @Transactional
    public void requestPasswordReset(String email, Locale locale) {
        Optional<User> userOpt = userService.findByMail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            PasswordResetToken token = passwordResetTokenService.createToken(user);
            emailService.sendPasswordResetEmail(user.getEmail(), token.getToken(), locale);
        }
        // Always return success to prevent email enumeration
    }

    @Override
    @Transactional
    public void resetPassword(int userId, String token, String newPassword) {
        // Validate token
        if (!passwordResetTokenService.isValidToken(token)) {
            throw new IllegalArgumentException("Invalid or expired token");
        }

        // Get token and verify it belongs to the user
        Optional<PasswordResetToken> tokenOpt = passwordResetTokenService.findByToken(token);
        if (tokenOpt.isEmpty()) {
            throw new IllegalArgumentException("Invalid token");
        }

        PasswordResetToken passwordToken = tokenOpt.get();
        if (passwordToken.getUser().getId() != userId) {
            throw new IllegalArgumentException("Token does not belong to this user");
        }

        // Change password and delete token
        User user = passwordToken.getUser();
        userService.changePassword(user.getEmail(), newPassword);
        passwordResetTokenService.deleteToken(token);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TokenValidationResult> validateToken(String token) {
        if (token == null || token.isEmpty()) {
            return Optional.empty();
        }

        if (!passwordResetTokenService.isValidToken(token)) {
            return Optional.empty();
        }

        Optional<PasswordResetToken> tokenOpt = passwordResetTokenService.findByToken(token);
        if (tokenOpt.isPresent()) {
            int userId = tokenOpt.get().getUser().getId();
            return Optional.of(new TokenValidationResult(userId, true));
        }

        return Optional.empty();
    }
}




