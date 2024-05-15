package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.UserDao;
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
        final User user = new User(firstName, lastName, email, Integer.parseInt(phone), password, false);
        em.persist(user);
        return user;
    }

    @Override
    public boolean mailAvailable(String email) {
        TypedQuery<Long> query = em.createQuery("select count(*) from User where email = :email", Long.class);
        query.setParameter("email", email);
        Long count = query.getSingleResult();
        return count == 0;
    }

    @Override
    public Optional<User> findByMail(String email) {
        TypedQuery<User> query = em.createQuery("from User where email = :email", User.class);
        query.setParameter("email", email);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public void changePassword(String email, String password) {
        //todo
    }

    @Override
    public void setIsChef(int idUser) {
        //todo
    }

    @Override
    public String getUserName(int idUser) {
        User user = em.find(User.class, idUser);
        return user.getFirstName() + " " + user.getLastName();
    }
}
