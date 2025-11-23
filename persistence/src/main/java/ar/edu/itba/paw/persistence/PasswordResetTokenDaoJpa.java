package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.PasswordResetTokenDao;
import ar.edu.itba.paw.models.PasswordResetToken;
import ar.edu.itba.paw.models.User;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public class PasswordResetTokenDaoJpa implements PasswordResetTokenDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public PasswordResetToken create(User user, String token, LocalDateTime expiryDate) {
        final PasswordResetToken resetToken = new PasswordResetToken(token, user, expiryDate);
        em.persist(resetToken);
        return resetToken;
    }

    @Override
    public Optional<PasswordResetToken> findByToken(String token) {
        final TypedQuery<PasswordResetToken> query = em.createQuery("from PasswordResetToken where token = :token", PasswordResetToken.class);
        query.setParameter("token", token);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public void delete(PasswordResetToken token) {
        // Merge first in case the entity is detached
        PasswordResetToken managed = em.merge(token);
        em.remove(managed);
    }

    @Override
    public void deleteByUserId(int userId) {
        final TypedQuery<PasswordResetToken> query = em.createQuery("from PasswordResetToken where user.id = :userId", PasswordResetToken.class);
        query.setParameter("userId", userId);
        query.getResultList().forEach(em::remove);
    }
}
