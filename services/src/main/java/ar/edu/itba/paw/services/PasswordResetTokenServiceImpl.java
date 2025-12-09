package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.PasswordResetTokenDao;
import ar.edu.itba.paw.interfaces.PasswordResetTokenService;
import ar.edu.itba.paw.models.PasswordResetToken;
import ar.edu.itba.paw.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PasswordResetTokenServiceImpl implements PasswordResetTokenService {

    private static final int EXPIRATION_HOURS = 24;

    private final PasswordResetTokenDao passwordResetTokenDao;

    @Autowired
    public PasswordResetTokenServiceImpl(PasswordResetTokenDao passwordResetTokenDao) {
        this.passwordResetTokenDao = passwordResetTokenDao;
    }

    @Transactional
    @Override
    public PasswordResetToken createToken(User user) {
        // Remove existing tokens for this user
        passwordResetTokenDao.deleteByUserId(user.getId());

        String token = UUID.randomUUID().toString();
        LocalDateTime expiryDate = LocalDateTime.now().plusHours(EXPIRATION_HOURS);
        return passwordResetTokenDao.create(user, token, expiryDate);
    }

    @Override
    public Optional<PasswordResetToken> findByToken(String token) {
        return passwordResetTokenDao.findByToken(token);
    }

    @Override
    public boolean isValidToken(String token) {
        Optional<PasswordResetToken> passToken = passwordResetTokenDao.findByToken(token);
        return passToken.isPresent() && !isTokenExpired(passToken.get());
    }

    @Transactional
    @Override
    public void deleteToken(String token) {
        passwordResetTokenDao.findByToken(token).ifPresent(passwordResetTokenDao::delete);
    }

    @Transactional
    @Override
    public void deleteByUserId(int userId) {
        passwordResetTokenDao.deleteByUserId(userId);
    }

    private boolean isTokenExpired(PasswordResetToken passToken) {
        return passToken.getExpiryDate().isBefore(LocalDateTime.now());
    }
}
