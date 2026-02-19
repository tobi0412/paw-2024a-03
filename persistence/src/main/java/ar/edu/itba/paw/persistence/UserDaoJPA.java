package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.UserDao;
import ar.edu.itba.paw.models.SQLEscape;
import ar.edu.itba.paw.models.User;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.util.Optional;

@Repository
public class UserDaoJPA implements UserDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Optional<User> findById(int id) {
        return Optional.ofNullable(em.find(User.class, id));
    }

    @Override
    public User register(String firstName, String lastName, String email, String password, String phone) {
        final User user = new User(SQLEscape.escapeSql(firstName), SQLEscape.escapeSql(lastName), SQLEscape.escapeSql(email), SQLEscape.escapeSql(phone), password, false);
        em.persist(user);
        em.flush();
        return user;
    }

    @Override
    public boolean mailAvailable(String email) {
        TypedQuery<Long> query = em.createQuery("select count(*) from User where email = :email", Long.class);
        query.setParameter("email", SQLEscape.escapeSql(email));
        Long count = query.getSingleResult();
        return count == 0;
    }

    @Override
    public Optional<User> findByMail(String email) {
        TypedQuery<User> query = em.createQuery("from User where email = :email", User.class);
        query.setParameter("email", SQLEscape.escapeSql(email));
        return query.getResultList().stream().findFirst();
    }

    @Override
    public void changePassword(String email, String password) {
        TypedQuery<User> query = em.createQuery("from User where email = :email", User.class);
        query.setParameter("email", SQLEscape.escapeSql(email));
        Optional<User> userOptional = query.getResultList().stream().findFirst();

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setPassword(password);
            em.merge(user);
            em.flush();
        }
    }

    @Override
    public void setIsChef(int idUser) {
        User user = em.find(User.class, idUser);
        if (user != null) {
            user.setChef(true);
        }
    }

    @Override
    public User editUser(int id, String firstName, String lastName, String phone){
        User user = em.find(User.class, id);
        if (user == null) {
            throw new IllegalArgumentException("User with id " + id + " not found");
        }
        if (firstName != null) {
            user.setFirstName(SQLEscape.escapeSql(firstName));
        }
        if (lastName != null) {
            user.setLastName(SQLEscape.escapeSql(lastName));
        }
        if (phone != null) {
            user.setPhoneNumber(SQLEscape.escapeSql(phone));
        }
        return user;
    }
    @Override
    public String getUserName(int idUser) {
        User user = em.find(User.class, idUser);
        return user.getFirstName() + " " + user.getLastName();
    }

    @Override
    public String getLanguage(int idUser) {
        User user = em.find(User.class, idUser);
        if (user != null) {
            return user.getLanguage();
        }
        return null;
    }

    @Override
    public void setLanguage(int idUser, String language) {
        User user = em.find(User.class, idUser);
        if (user != null) {
            user.setLanguage(language);
            em.flush(); // Asegurar que los cambios se persistan
        }
    }
}
