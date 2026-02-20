package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.EmailService;
import ar.edu.itba.paw.interfaces.PasswordResetService;
import ar.edu.itba.paw.interfaces.PasswordResetTokenService;
import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.exceptions.InvalidPasswordResetTokenException;
import ar.edu.itba.paw.interfaces.exceptions.PasswordEmptyException;
import ar.edu.itba.paw.interfaces.exceptions.PasswordMismatchException;
import ar.edu.itba.paw.interfaces.exceptions.PasswordTooShortException;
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
            emailService.sendPasswordResetEmail(user, token.getToken());
        }
        // Siempre retornamos exito para que no sepan si el email existe o no
    }

    @Override
    @Transactional
    public void resetPassword(int userId, String token, String newPassword, String repeatPassword) {
        // Validar contraseñas
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new PasswordEmptyException();
        }

        if (newPassword.length() < 8) {
            throw new PasswordTooShortException();
        }

        if (repeatPassword == null || !newPassword.equals(repeatPassword)) {
            throw new PasswordMismatchException();
        }

        // Validar token
        if (!passwordResetTokenService.isValidToken(token)) {
            throw new InvalidPasswordResetTokenException();
        }

        Optional<PasswordResetToken> tokenOpt = passwordResetTokenService.findByToken(token);
        if (tokenOpt.isEmpty()) {
            throw new InvalidPasswordResetTokenException();
        }

        PasswordResetToken passwordToken = tokenOpt.get();
        if (passwordToken.getUser().getId() != userId) {
            throw new InvalidPasswordResetTokenException();
        }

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




