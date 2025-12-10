package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ReviewDao;
import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.models.User;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class ReviewDaoJPA implements ReviewDao {

    @PersistenceContext
    private EntityManager em;

    @Override
    public Review create(int rating, String comment, Chef chef, User user, LocalDateTime date) {
        final Review review = new Review(rating, comment, chef, user, date);
        em.persist(review);
        return review;
    }

    @Override
    public List<Review> getReviewsByChef(Chef chef, int orderBy, int page, int size) {
        return getReviewsByIds(idsQueryBuilder(orderBy, chef, page, size), orderBy);
    }

    @Override
    public boolean nextPage(Chef chef, int page, int size) {
        return !idsQueryBuilder(0, chef, page + 1, size).isEmpty();
    }

    private List<Review> getReviewsByIds(List<Integer> ids, int orderBy) {
        TypedQuery<Review> query;
        if (orderBy == -1) {
            query = em.createQuery("from Review r where r.id IN :list order by r.rating asc", Review.class);
        } else if (orderBy == 1) {
            query = em.createQuery("from Review r where r.id IN :list order by r.rating desc", Review.class);
        } else if (orderBy == 2) {
            query = em.createQuery("from Review r where r.id IN :list order by r.date desc", Review.class);
        } else {
            query = em.createQuery("from Review r where r.id IN :list", Review.class);
        }
        return query.setParameter("list", ids).getResultList();
    }

    private List<Integer> idsQueryBuilder(int orderBy, Chef chef, int page, int size) {
        StringBuilder stringQuery = new StringBuilder(
                "SELECT reviewid FROM review WHERE comment IS NOT NULL AND comment != '' AND fk_chef = ?1");
        if (orderBy == -1) {
            stringQuery.append(" order by rating asc");
        } else if (orderBy == 1) {
            stringQuery.append(" order by rating desc");
        } else if (orderBy == 2) {
            stringQuery.append(" order by date desc");
        }
        Query query = em.createNativeQuery(stringQuery.toString());
        query.setParameter(1, chef.getId());
        query.setFirstResult((page - 1) * size);
        query.setMaxResults(size);

        List<Object> idObjects = query.getResultList();

        return idObjects.stream()
                .map(id -> ((Number) id).intValue())
                .collect(Collectors.toList());
    }

    @Override
    public List<Review> getReviewsByUser(User user) {
        return em.createQuery("from Review r where r.user = :user", Review.class)
                .setParameter("user", user)
                .getResultList();
    }

    @Override
    public int[] getRatingQuantity(Chef chef) {
        int[] toReturn = new int[5];
        for (int rating = 0; rating <= 4; rating++) {
            toReturn[rating] = em
                    .createQuery("select count(*) from Review r where r.chef = :chef and r.rating = :rating",
                            Long.class)
                    .setParameter("chef", chef)
                    .setParameter("rating", rating + 1)
                    .getSingleResult().intValue();
        }
        return toReturn;
    }

    @Override
    public int getTotalReviewCount(Chef chef) {
        return em.createQuery("select count(*) from Review r where r.chef = :chef", Long.class)
                .setParameter("chef", chef)
                .getSingleResult().intValue();
    }

    // Creo q no se usa
    @Override
    public List<Review> getReviewsByChef(Chef chef, int orderBy) {
        // -1: min rating first
        // 1: max rating first
        // 2: newest first
        TypedQuery<Review> query;
        if (orderBy == -1) {
            query = em.createQuery(
                    "from Review r where r.chef = :chef order by r.rating asc",
                    Review.class);
        } else if (orderBy == 1) {
            query = em.createQuery(
                    "from Review r where r.chef = :chef order by r.rating desc",
                    Review.class);
        } else if (orderBy == 2) {
            query = em.createQuery(
                    "from Review r where r.chef = :chef order by r.date desc",
                    Review.class);
        } else {
            query = em.createQuery("from Review r where r.chef = :chef",
                    Review.class);
        }
        return query.setParameter("chef", chef).getResultList();
    }

}
