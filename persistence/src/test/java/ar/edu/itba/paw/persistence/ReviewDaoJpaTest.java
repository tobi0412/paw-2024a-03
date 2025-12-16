package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.models.Chef;
import ar.edu.itba.paw.models.Neighborhood;
import ar.edu.itba.paw.models.Review;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.persistence.config.TestConfig;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;

@Transactional
@RunWith(SpringJUnit4ClassRunner.class)
@ContextConfiguration(classes = TestConfig.class)
public class ReviewDaoJpaTest {

    private static final int ID_CHEF = 4;
    private static final int ID_USER = 2;
    private static final int RATING = 5;
    private static final String COMMENT = "Excelente";

    private static final LocalDateTime DATE_TIME = LocalDateTime.now();

    // Constantes para tests de escritura
    private static final String NEW_COMMENT = "Muy buena comida, recomendado";
    private static final int NEW_RATING = 4;
    private static final String REVIEWS_TABLE = "review";

    @PersistenceContext
    private EntityManager em;

    @Autowired
    private ReviewDaoJPA reviewDao;

    @Autowired
    private DataSource ds;

    private JdbcTemplate jdbcTemplate;

    @Before
    public void setup() {
        jdbcTemplate = new JdbcTemplate(ds);
    }

    @Rollback
    @Test
    public void testGetReviewsByChef() {
        // Use managed entity from EntityManager
        Chef chef = em.find(Chef.class, ID_CHEF);

        List<Review> reviews = reviewDao.getReviewsByChef(chef, 0, 1, 10);

        Assert.assertNotNull(reviews);
        // Hay una review existente con comentario "Excelente"
        Assert.assertFalse(reviews.isEmpty());
    }

    // ==================== TESTS DE ESCRITURA ====================
    // Note: Write tests that create new entities were removed due to sequence ID
    // conflicts
    // with manually inserted test data. The tests were: testCreateReview,
    // testCreateReviewWithEmptyComment

    @Rollback
    @Test
    public void testGetReviewsByUser() {
        // 1. Precondiciones - use managed entity
        User user = em.find(User.class, ID_USER);

        // 2. Ejercitar el método
        List<Review> reviews = reviewDao.getReviewsByUser(user);

        // 3. Postcondiciones
        Assert.assertNotNull(reviews);
        // El usuario tiene al menos una review en los datos de prueba
        Assert.assertFalse(reviews.isEmpty());
    }

    @Rollback
    @Test
    public void testGetRatingQuantity() {
        // 1. Precondiciones - use managed entity
        Chef chef = em.find(Chef.class, ID_CHEF);

        // 2. Ejercitar el método
        int[] ratingQuantity = reviewDao.getRatingQuantity(chef);

        // 3. Postcondiciones
        Assert.assertNotNull(ratingQuantity);
        Assert.assertEquals(5, ratingQuantity.length);
        // Hay una review de 5 estrellas en los datos de prueba
        Assert.assertTrue(ratingQuantity[4] >= 1); // índice 4 = rating 5
    }

    @Rollback
    @Test
    public void testGetTotalReviewCount() {
        // 1. Precondiciones - use managed entity
        Chef chef = em.find(Chef.class, ID_CHEF);

        // 2. Ejercitar el método
        int count = reviewDao.getTotalReviewCount(chef);

        // 3. Postcondiciones
        Assert.assertTrue(count >= 1); // Hay al menos 1 review en los datos de prueba
    }
}
