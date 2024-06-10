package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ReviewDao;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.models.User;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class ReviewDaoJPA implements ReviewDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Review create(int rating, String comment, Chef chef, User user, Timestamp date) {
        final Review review = new Review(rating, comment, chef, user, date);
        em.persist(review);
        return review;
    }

    @Override
    public List<Review> getReviewsByChef(Chef chef) {
        return em.createQuery("from Review r where r.chef = :chef AND r.comment IS NOT NULL AND r.comment != ''", Review.class)
                .setParameter("chef", chef)
                .getResultList();
    }

    @Override
    public List<Review> getReviewsByUser(User user) {
        return em.createQuery("from Review r where r.user = :user", Review.class)
                .setParameter("user", user)
                .getResultList();
    }

    @Override
    public int[] getRatingQuantity(Chef chef){
        int[] toReturn = new int[5];
        for(int rating = 0; rating <= 4; rating++){
            toReturn[rating] = em.createQuery("select count(*) from Review r where r.chef = :chef and r.rating = :rating", Long.class)
                    .setParameter("chef", chef)
                    .setParameter("rating", rating+1)
                    .getSingleResult().intValue();
        }
        return toReturn;
    }
}
