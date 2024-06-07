package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ReviewDao;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.models.User;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

@Repository
public class ReviewDaoJPA implements ReviewDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Review create(int rating, String comment, Chef chef, User user) {
        final Review review = new Review(rating, comment, chef, user);
        em.persist(review);
        return review;
    }

    @Override
    public List<Review> getReviewsByChef(Chef chef) {
        return em.createQuery("from Review r where r.chef = :chef", Review.class)
                .setParameter("chef", chef)
                .getResultList();
    }

    @Override
    public List<Review> getReviewsByUser(User user) {
        return em.createQuery("from Review r where r.user = :user", Review.class)
                .setParameter("user", user)
                .getResultList();
    }
}
